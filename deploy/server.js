const express = require('express');
const sqlite3 = require('sqlite3').verbose();
const cors = require('cors');
const jwt = require('jsonwebtoken');
const bcrypt = require('bcryptjs');
const nodemailer = require('nodemailer');
require('dotenv').config();

const app = express();
const PORT = process.env.PORT || 5000;
const JWT_SECRET = process.env.JWT_SECRET || 'bill_keeper_jwt_super_key';

// Middleware
app.use(express.json());
app.use(cors());

// Initialize SQLite database
const db = new sqlite3.Database('./billkeeper_cloud.db', (err) => {
    if (err) {
        console.error('SQLite Database connection failed:', err.message);
    } else {
        console.log('Connected to Bill Keeper production cloud database.');
        createTables();
    }
});

function createTables() {
    db.serialize(() => {
        // Users table
        db.run(`CREATE TABLE IF NOT EXISTS users (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            email TEXT UNIQUE,
            password TEXT,
            isPro INTEGER DEFAULT 0,
            isAdmin INTEGER DEFAULT 0
        )`);

        // Bills table
        db.run(`CREATE TABLE IF NOT EXISTS bills (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            userId INTEGER,
            title TEXT,
            amount REAL,
            category TEXT,
            dueDate TEXT,
            status TEXT,
            notes TEXT,
            createdAt INTEGER,
            FOREIGN KEY(userId) REFERENCES users(id)
        )`);

        // Transactions table
        db.run(`CREATE TABLE IF NOT EXISTS transactions (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            userId INTEGER,
            gateway TEXT,
            amount REAL,
            status TEXT,
            timestamp INTEGER,
            FOREIGN KEY(userId) REFERENCES users(id)
        )`);

        // Config Table
        db.run(`CREATE TABLE IF NOT EXISTS system_config (
            id INTEGER PRIMARY KEY,
            premiumPrice REAL DEFAULT 9.99
        )`);

        // Seed default settings and system config
        db.get("SELECT COUNT(*) as count FROM system_config", (err, row) => {
            if (row && row.count === 0) {
                db.run("INSERT INTO system_config (id, premiumPrice) VALUES (1, 9.99)");
            }
        });
    });
}

// Nodemailer transport setup (falls back to console logger if SMTP is unconfigured)
const transporter = nodemailer.createTransport({
    host: process.env.SMTP_HOST || 'smtp.mailtrap.io',
    port: process.env.SMTP_PORT || 2525,
    auth: {
        user: process.env.SMTP_USER || '',
        pass: process.env.SMTP_PASS || ''
    }
});

// Helper for automated emails
async function dispatchEmailNotification(to, subject, text) {
    if (!process.env.SMTP_USER || !process.env.SMTP_PASS) {
        console.log(`[AUTONOMOUS EMAIL SIMULATION (SMTP unconfigured)]:`);
        console.log(`To: ${to}`);
        console.log(`Subject: ${subject}`);
        console.log(`Content:\n${text}\n---------------------------`);
        return true;
    }

    try {
        await transporter.sendMail({
            from: process.env.EMAIL_FROM || '"Bill Keeper Cloud" <noreply@billkeeper.cloud>',
            to,
            subject,
            text
        });
        console.log(`Email successfully dispatched via SMTP to: ${to}`);
        return true;
    } catch (err) {
        console.error('Failed to deliver SMTP mail: ', err.message);
        return false;
    }
}

// ---------------- REST API ROUTES ----------------

// Base Health endpoint
app.get('/health', (req, res) => {
    res.json({ status: 'Online', database: 'Connected', timestamp: new Date() });
});

// Get Premium Config Price
app.get('/api/config', (req, res) => {
    db.get("SELECT premiumPrice FROM system_config WHERE id = 1", (err, row) => {
        if (err || !row) return res.status(500).json({ error: 'Failed to retrieve configs' });
        res.json(row);
    });
});

// Update Premium Price (Admin Only API)
app.post('/api/admin/config', (req, res) => {
    const { newPrice, adminToken } = req.body;
    try {
        const decoded = jwt.verify(adminToken, JWT_SECRET);
        if (!decoded.isAdmin) return res.status(403).json({ error: 'Administrative access required' });

        db.run("UPDATE system_config SET premiumPrice = ? WHERE id = 1", [newPrice], function(err) {
            if (err) return res.status(500).json({ error: 'Failed to update license rates' });
            res.json({ success: true, updatedPrice: newPrice });
        });
    } catch {
        res.status(401).json({ error: 'Signature authorization invalid' });
    }
});

// User Register
app.post('/api/auth/register', (req, res) => {
    const { email, password, isAdmin } = req.body;
    if (!email || !password) return res.status(400).json({ error: 'Missing credentials' });

    const hashedPassword = bcrypt.hashSync(password, 8);
    const adminFlag = isAdmin ? 1 : 0;

    db.run(
        "INSERT INTO users (email, password, isPro, isAdmin) VALUES (?, ?, 0, ?)",
        [email, hashedPassword, adminFlag],
        function(err) {
            if (err) return res.status(400).json({ error: 'Account already registered' });
            res.status(201).json({ success: true, message: 'Account registry certified' });
        }
    );
});

// User Login
app.post('/api/auth/login', (req, res) => {
    const { email, password } = req.body;
    if (!email || !password) return res.status(400).json({ error: 'Information empty' });

    db.get("SELECT * FROM users WHERE email = ?", [email], (err, user) => {
        if (err || !user) return res.status(404).json({ error: 'Account with email not found' });

        const isPasswordValid = bcrypt.compareSync(password, user.password);
        if (!isPasswordValid) return res.status(401).json({ error: 'Invalid authentication secret' });

        const token = jwt.sign({ id: user.id, email: user.email, isAdmin: user.isAdmin }, JWT_SECRET, { expiresIn: '7d' });
        res.json({
            token,
            user: { id: user.id, email: user.email, isPro: user.isPro === 1, isAdmin: user.isAdmin === 1 }
        });
    });
});

// Synchronize user bills (Upload local delta and download cloud delta)
app.post('/api/bills/sync', (req, res) => {
    const authHeader = req.headers.authorization;
    if (!authHeader) return res.status(401).json({ error: 'Authentication missing' });

    const token = authHeader.split(' ')[1];
    try {
        const decoded = jwt.verify(token, JWT_SECRET);
        const userId = decoded.id;
        const { localBills } = req.body; // Array of locally added bills

        db.serialize(() => {
            // Upload local bills
            if (Array.isArray(localBills) && localBills.length > 0) {
                const stmt = db.prepare("INSERT OR REPLACE INTO bills (id, userId, title, amount, category, dueDate, status, notes, createdAt) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");
                localBills.forEach(b => {
                    stmt.run(b.id || null, userId, b.title, b.amount, b.category, b.dueDate, b.status, b.notes || '', b.createdAt || Date.now());
                });
                stmt.finalize();
            }

            // Return full set of user bills synchronized in cloud
            db.all("SELECT * FROM bills WHERE userId = ? ORDER BY createdAt DESC", [userId], (err, rows) => {
                if (err) return res.status(500).json({ error: 'Cloud queries failed' });
                res.json({ synchronizedBills: rows });
            });
        });
    } catch {
        res.status(401).json({ error: 'Invalid token signature' });
    }
});

// Process Pro Gateway Webhook
app.post('/api/billing/checkout', (req, res) => {
    const { token, gateway, amount } = req.body;
    try {
        const decoded = jwt.verify(token, JWT_SECRET);
        const userId = decoded.id;

        db.serialize(() => {
            // Log Gateway transaction
            db.run(
                "INSERT INTO transactions (userId, gateway, amount, status, timestamp) VALUES (?, ?, ?, 'Completed', ?)",
                [userId, gateway, amount, Date.now()],
                function(err) {
                    if (err) return res.status(500).json({ error: 'Gateway listing failed' });

                    // Upgrade User To PRO Licensure
                    db.run("UPDATE users SET isPro = 1 WHERE id = ?", [userId], function(err) {
                        if (err) return res.status(500).json({ error: 'License unlock failed' });

                        // Deliver receipt invoice via notification transport
                        dispatchEmailNotification(
                            decoded.email,
                            "Invoice Certified: Welcome to Bill Keeper Premium!",
                            `Hi ${decoded.email},\n\nWe successfully authorized your charge of $${amount} via ${gateway}.\n\nYour account is upgraded to LIFETIME PREMIUM.\n\nKeep organizer files synced on your device anytime!\n\nWarm regards,\nBill Keeper Webhook Processor`
                        );

                        res.json({ success: true, isPro: true });
                    });
                }
            );
        });
    } catch {
        res.status(401).json({ error: 'Authentication signature corrupted' });
    }
});

// Start Express cloud sync daemon
app.listen(PORT, () => {
    console.log(`===============================================`);
    console.log(`🚀 BILL KEEPER CLOUD SYNC SERVER ACTIVE`);
    console.log(`Port: ${PORT}`);
    console.log(`Environment: Production Cluster`);
    console.log(`API URL: http://localhost:${PORT}/health`);
    console.log(`===============================================`);
});
