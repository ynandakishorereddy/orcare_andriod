# ORCare Full Stack Setup Guide 🚀

## 📋 Prerequisites Checklist

- ✅ Backend files updated with Supabase routes
- ✅ Web app ready to connect
- ✅ Android app ready to connect
- ⏳ Need: Supabase project with API keys

---

## **PHASE 1: Supabase Setup (10 minutes)**

### Step 1: Create Supabase Project
1. Go to [supabase.com](https://supabase.com)
2. Sign up / Log in
3. Click **"New project"**
4. Fill in:
   - **Project name**: `orcare` (or your choice)
   - **Database password**: Save this securely
   - **Region**: Select closest to your users
5. Click **"Create new project"** and wait 2-3 minutes

### Step 2: Get API Keys
1. In Supabase dashboard, go to **Settings → API**
2. Copy these values:
   - **Project URL** → `SUPABASE_URL`
   - **Service Role Secret** → `SUPABASE_SERVICE_ROLE_KEY`
3. Keep these safe! 🔐

### Step 3: Create Database Schema
1. In Supabase, go to **SQL Editor**
2. Click **"New query"**
3. Paste the contents of `backend/migrations/001_create_tables.sql`
4. Click **"Run"**
5. Wait for tables to be created ✅

---

## **PHASE 2: Backend Setup (15 minutes)**

### Step 1: Update `.env` File

Edit `backend/.env` and replace with:

```env
# Server
PORT=3000
NODE_ENV=production

# Supabase (Replace these with your actual values!)
SUPABASE_URL=https://your-project-id.supabase.co
SUPABASE_SERVICE_ROLE_KEY=your-service-role-key-here

# Database (Optional - for direct Postgres connection)
DATABASE_URL=postgresql://postgres.YOUR_PASSWORD@aws-1-ap-northeast-2.pooler.supabase.com:6543/postgres

# Gemini AI
GEMINI_API_KEY=AIzaSyBFT4BpS3xeu-z8dOHc4dgexkdjMznV674

# Email (Brevo)
BREVO_SMTP_HOST=smtp-relay.brevo.com
BREVO_SMTP_PORT=587
BREVO_SMTP_USER=a26b91001@smtp-brevo.com
BREVO_SMTP_PASS=xsmtpsib-e569d230bcbd6492b38ba37c3d885cc5df9ef9b54ebce9a2ff16f77e0b53f330-uknXQzMnGMtLJPvL
FROM_NAME=ORCare
FROM_EMAIL=orcare325@gmail.com

# JWT
JWT_SECRET=orcare_secret_key_123

# CORS (For cloud deployment)
CORS_ORIGINS=http://localhost:3000,http://localhost:8081,http://10.0.2.2:3000,https://your-deployed-domain.com
```

### Step 2: Install Dependencies
```bash
cd backend
npm install
```

### Step 3: Start Backend
```bash
npm run dev
# or for production:
npm start
```

✅ You should see:
```
🚀 ORCare Backend Server is LIVE on port 3000
✅ Supabase PostgreSQL Connected Successfully!
```

---

## **PHASE 3: Web App Setup (5 minutes)**

### Step 1: Update API Endpoint
Edit `web/.env.local` (create if doesn't exist):

```env
# For local development:
EXPO_PUBLIC_API_BASE_URL=http://localhost:3000

# For cloud deployment:
EXPO_PUBLIC_API_BASE_URL=https://your-deployed-backend.com
```

### Step 2: Start Web App
```bash
cd web
npm start
```

Then press:
- `w` for web browser
- `i` for iOS simulator (if on Mac)
- `a` for Android emulator

✅ Should show login screen

---

## **PHASE 4: Android App Setup (10 minutes)**

### Step 1: Update Backend URL
Edit `app/src/main/java/com/simats/orcare/data/api/RetrofitClient.kt`

For **local development** (emulator on same PC):
```kotlin
private const val BASE_URL = "http://10.0.2.2:3000/"
```

For **physical device**:
```kotlin
private const val BASE_URL = "http://YOUR_LAPTOP_IP:3000/"
```

For **cloud deployment**:
```kotlin
private const val BASE_URL = "https://your-deployed-backend.com/"
```

### Step 2: Build & Run
```bash
# In Android Studio:
1. Click "Build → Build Bundle(s) / APK(s) → Build APK(s)"
2. Wait for build to complete
3. Click "Run" or connect your device and deploy
```

✅ Should show login screen

---

## **PHASE 5: Cloud Deployment (30 minutes)**

### Option A: Render.com (Recommended - Free tier available)

1. **Push code to GitHub**
   ```bash
   git init
   git add .
   git commit -m "Initial commit"
   git push origin main
   ```

2. **Create Render Service**
   - Go to [render.com](https://render.com)
   - Click **"New +"** → **"Web Service"**
   - Connect your GitHub repo
   - Fill in:
     - **Name**: `orcare-backend`
     - **Environment**: `Node`
     - **Build Command**: `npm install`
     - **Start Command**: `npm start`
   - Add environment variables from your `.env`

3. **Deploy**
   - Click **"Create Web Service"**
   - Wait for deployment (2-3 minutes)
   - Copy the deployed URL: `https://orcare-backend.onrender.com`

### Option B: Railway.app

1. Sign up at [railway.app](https://railway.app)
2. Create new project → Deploy from GitHub
3. Select your repo and main branch
4. Add environment variables
5. Deploy automatically!

### Option C: Heroku (Free tier removed, but similar process)

---

## **PHASE 6: Update All URLs After Deployment**

Once your backend is deployed to cloud:

### 1. Update Web App (`.env.local`)
```env
EXPO_PUBLIC_API_BASE_URL=https://your-deployed-backend.com
```

### 2. Update Android App (`RetrofitClient.kt`)
```kotlin
private const val BASE_URL = "https://your-deployed-backend.com/"
```

### 3. Update Backend CORS
Edit `backend/.env`:
```env
CORS_ORIGINS=http://localhost:3000,http://10.0.2.2:3000,https://your-deployed-backend.com
```

### 4. Restart Backend
Backend will automatically use new CORS settings.

---

## **PHASE 7: Testing Checklist ✅**

### Backend Endpoints
```bash
# Test connection
curl http://localhost:3000
# Should return: "ORCare backend is successfully connected"

# Test registration
curl -X POST http://localhost:3000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "test@example.com",
    "password": "Test@123",
    "age": 25,
    "gender": "male",
    "language": "en"
  }'

# Test login
curl -X POST http://localhost:3000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "Test@123"
  }'

# Test diseases endpoint
curl http://localhost:3000/api/content/diseases
```

### Web App
- [ ] Can see login screen
- [ ] Can register new account
- [ ] Can login with credentials
- [ ] Can see onboarding flow
- [ ] Can see home screen
- [ ] Can access all features

### Android App
- [ ] Can see login screen
- [ ] Can register new account
- [ ] Can login with credentials
- [ ] Can see onboarding flow
- [ ] Can see home screen

---

## **Troubleshooting 🔧**

### Issue: "Cannot connect to backend"
**Solution**: Check CORS configuration and ensure backend URL is correct in both web and Android apps.

### Issue: "PostgreSQL Connection Error"
**Solution**: Verify `SUPABASE_URL` and `SUPABASE_SERVICE_ROLE_KEY` in `.env`

### Issue: "Invalid token" in API calls
**Solution**: Make sure JWT_SECRET is the same in backend and ensure AuthContext is saving token correctly.

### Issue: "Emulator can't reach localhost:3000"
**Solution**: Use `http://10.0.2.2:3000` for Android emulator (special alias for host machine)

### Issue: "CORS error" on web app
**Solution**: Check `CORS_ORIGINS` in backend `.env` includes your web app's origin.

---

## **Next Steps**

1. ✅ Get Supabase credentials (Phase 1)
2. ✅ Update backend `.env` (Phase 2)
3. ✅ Test backend locally
4. ✅ Update web app endpoint (Phase 3)
5. ✅ Update Android app endpoint (Phase 4)
6. ✅ Deploy backend to cloud (Phase 5)
7. ✅ Update all app URLs to point to cloud deployment (Phase 6)
8. ✅ Run testing checklist (Phase 7)

---

**Questions?** Check the troubleshooting section or refer to individual README files in each folder.
