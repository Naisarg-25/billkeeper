# Bill Keeper Cloud Deployment Guide 🚀

This folder contains a complete, production-grade cloud synchronization, database persistence, and SMTP notification dispatch backend ready to host on cloud infrastructure (GCP, AWS, Heroku, etc.).

## System Architecture

```
📱 Android Client (Room SQLite DB)
      │
      ├── (REST Sync API) ──> 💻 Express Cloud Backend (Docker Container)
                                   │
                                   ├── [Local SQLite Volume] (Cloud persistence DB)
                                   └── [SMTP Outbox Gateway] (Outbound Emails)
```

By deploying this backend, the Android app is equipped with unlimited cloud synchronization, user verification, premium webhook authorization, and real automated emails.

---

## 🛠️ Local Bootstrapping

Ensure you have Docker and Docker Compose installed.

1. Navigate to this folder:
   ```bash
   cd deploy
   ```
2. Spawn the cluster locally:
   ```bash
   chmod +x deploy.sh
   ./deploy.sh
   ```
3. Test your server's health status at: `http://localhost:5000/health`

---

## ☁️ Production Cloud Deployment Settings

### Option 1: Google Cloud Run (Recommended for Speed & Free-Tier)
1. Install Google Cloud SDK.
2. Authenticate and select your project space:
   ```bash
   gcloud auth login
   gcloud config set project [YOUR_PROJECT_ID]
   ```
3. Build & Deploy with single command directly from this directory:
   ```bash
   gcloud run deploy bill-keeper-sync --source . --platform managed --allow-unauthenticated --port 5000
   ```
4. Copy the URL returned by GCP and update your Mobile SDK URL configs.

### Option 2: AWS Elastic Beanstalk (Docker Hub)
1. Initialize an Elastic Beanstalk Application under Docker platforms.
2. Create `Dockerrun.aws.json` containing:
   ```json
   {
     "AWSEBDockerrunVersion": "1",
     "Image": {
       "Name": "node:18-alpine",
       "Update": "true"
     },
     "Ports": [
       {
         "ContainerPort": "5000"
       }
     ]
   }
   ```
3. Upload the directory as a ZIP file to the AWS console.
4. Set environment configuration variables inside the AWS EBS Software Configuration panel.

### Option 3: Heroku Git Deployment
1. Log in and initiate a Heroku application structure:
   ```bash
   heroku login
   heroku create bill-keeper-sync
   ```
2. Assign environmental variables (SMTP setups, JWT secrets, database binds):
   ```bash
   heroku config:set JWT_SECRET=your_secret_key SMTP_USER=un_pass SMTP_PASS=secret
   ```
3. Push to deploy:
   ```bash
   git push heroku main
   ```

---

## ⚙️ Environment Configuration Controls

Update your `.env` or Docker Compose parameters:

| Variable | Description | Default |
|---|---|---|
| `PORT` | Public port listener for incoming sync calls | `5000` |
| `JWT_SECRET` | Secret cipher key used to validate user sync signatures | `bill_keeper_jwt_super_key` |
| `SMTP_HOST` | Host address of SMTP relay container | `smtp.mailtrap.io` |
| `SMTP_PORT` | Encryption port for dispatcher | `2525` |
| `SMTP_USER` | Mailbox authorization user | (Simulated fallback if blank) |
| `SMTP_PASS` | Connection validation password | (Simulated fallback if blank) |

Enjoy hosting your secure financial ledger cluster on the cloud!
