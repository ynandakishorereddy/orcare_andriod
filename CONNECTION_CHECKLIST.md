# ✅ ORCare Full Stack Connection Checklist

## 📊 Status: All Files Updated & Ready

### ✅ Backend Files Updated
- [x] `backend/routes/authRoutes.js` → Uses `authController_supabase.js`
- [x] `backend/routes/userRoutes.js` → Uses `userController_supabase.js`
- [x] `backend/routes/contentRoutes.js` → Uses `contentController_supabase.js`
- [x] `backend/routes/chatRoutes.js` → Uses `chatController_supabase.js`
- [x] `backend/routes/quizRoutes.js` → Uses `quizController_supabase.js`
- [x] `backend/middleware/` → All use `authMiddleware_supabase.js`
- [x] `backend/controllers/` → All `*_supabase.js` versions exist
- [x] `backend/.env` → Template with Supabase placeholders

### ✅ Web App Files Updated
- [x] `web/.env.local` → EXPO_PUBLIC_API_BASE_URL configured
- [x] Ready to connect to backend at `http://localhost:3000`

### ✅ Android App Files Updated
- [x] `app/src/main/java/com/simats/orcare/data/api/RetrofitClient.kt` → Fixed URL
- [x] Ready to connect to backend at `http://10.0.2.2:3000/` (emulator)

### ✅ Setup Documentation Created
- [x] `SETUP_GUIDE.md` → Comprehensive 7-phase setup guide
- [x] `QUICK_START.sh` → Interactive quick start script

---

## 🔴 CRITICAL: Before Running Anything

### ⚠️ You MUST Do This First:

1. **Go to Supabase** (https://supabase.com)
   - [ ] Create a new project
   - [ ] Wait for project to initialize (2-3 minutes)
   - [ ] Note your **Project ID** (visible in Settings → API)

2. **Get Your Credentials**
   - [ ] Go to **Settings → API**
   - [ ] Copy **Project URL** (e.g., `https://your-project.supabase.co`)
   - [ ] Copy **Service Role Secret** (the long key)
   - [ ] **⚠️ Keep these SAFE!** They're like passwords

3. **Update `backend/.env`**
   ```
   SUPABASE_URL=https://your-project.supabase.co
   SUPABASE_SERVICE_ROLE_KEY=your-long-service-role-secret
   ```

4. **Create Database Schema**
   - [ ] In Supabase: Go to **SQL Editor → New Query**
   - [ ] Paste entire content of `backend/migrations/001_create_tables.sql`
   - [ ] Click **Run**
   - [ ] Wait for ✅ "Success"

---

## 🚀 Step-by-Step: Getting Everything Connected

### Phase 1: Backend (15 minutes)

```bash
# 1. Install dependencies
cd backend
npm install

# 2. (Update .env with Supabase credentials - as above)

# 3. Start backend
npm run dev
```

✅ You should see:
```
🚀 ORCare Backend Server is LIVE on port 3000
✅ Supabase PostgreSQL Connected Successfully!
```

### Phase 2: Web App (5 minutes)

```bash
# In a new terminal
cd web
npm start

# Choose:
# Press 'w' for web browser
# Press 'i' for iOS (Mac only)
# Press 'a' for Android emulator
```

✅ Should load at http://localhost:3000 with **login screen**

### Phase 3: Android App (10 minutes)

**Option A: Android Emulator (Same PC)**
- URL: `http://10.0.2.2:3000/` ← Already set! ✅

**Option B: Physical Device (Same WiFi)**
- URL: `http://YOUR_PC_IP:3000/` 
- Find your PC IP: Open Command Prompt, type `ipconfig`, look for IPv4 like `192.168.1.x`
- Edit `RetrofitClient.kt`:
  ```kotlin
  private const val BASE_URL = "http://192.168.1.100:3000/"
  ```

**Option C: Physical Device (Different Network/Cloud Later)**
- URL: `https://your-deployed-backend.com/`
- Deploy backend to Render/Railway first (see SETUP_GUIDE.md)

Build and run in Android Studio:
```
Build → Build APK
Run
```

✅ Should show **login screen**

---

## 🧪 Testing Checklist

### Test 1: Backend Health Check
```bash
curl http://localhost:3000
# Expected: "ORCare backend is successfully connected"
```

### Test 2: Database Connection
```bash
npm run dev
# Look for: ✅ Supabase PostgreSQL Connected Successfully!
```

### Test 3: Register Endpoint
```bash
curl -X POST http://localhost:3000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "test@example.com",
    "password": "Test@123456",
    "age": 25,
    "gender": "male",
    "language": "en"
  }'
```

Expected response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "uuid",
    "email": "test@example.com",
    "name": "Test User"
  }
}
```

### Test 4: Login Endpoint
```bash
curl -X POST http://localhost:3000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "Test@123456"
  }'
```

### Test 5: Get Diseases (Public Endpoint)
```bash
curl http://localhost:3000/api/content/diseases
```

### Test 6: Web App Connection
- [ ] Open http://localhost:3000 in browser
- [ ] See login screen
- [ ] Can type email and password without errors
- [ ] Click Register/Login button

### Test 7: Android App Connection
- [ ] Open app in emulator/device
- [ ] See login screen
- [ ] Can type email and password
- [ ] Click Register/Login button

---

## 🔧 Troubleshooting

### Issue: "Cannot GET /" in web browser
**Solution**: Make sure backend is running (`npm run dev` in backend folder)

### Issue: "Cannot connect to http://localhost:3000"
**Solution**: 
- Make sure backend is running
- Check if port 3000 is already in use
- Try different port: Edit `PORT=3001` in `.env`

### Issue: "ENOENT: no such file or directory" when starting backend
**Solution**: 
```bash
cd backend
npm install
```

### Issue: "Missing SUPABASE_URL or SUPABASE_SERVICE_ROLE_KEY"
**Solution**: 
- You haven't updated `.env` yet!
- Go back to **CRITICAL** section above
- Get credentials from Supabase
- Update `.env` file

### Issue: "Supabase Connection Error"
**Possible causes**:
1. `.env` values are wrong (copy-paste again)
2. Supabase project not fully initialized (wait 5 min, refresh)
3. Database schema not created (run SQL migrations)
4. Service role key is invalid (verify in Supabase dashboard)

### Issue: "CORS error" on web app
**Solution**: Check `CORS_ORIGINS` in `backend/.env` includes `http://localhost:3000`

### Issue: Android emulator can't reach backend
**Solution**: Use `http://10.0.2.2:3000/` NOT `localhost:3000`

---

## 📱 Ready to Deploy to Cloud?

Once everything works locally:

1. **Deploy backend** (Render recommended - free tier)
   - See Phase 5 in SETUP_GUIDE.md
   - Get your deployed URL

2. **Update web app** 
   ```
   EXPO_PUBLIC_API_BASE_URL=https://your-deployed-backend.com
   amp rebuild
   npm start
   ```

3. **Update Android app**
   ```kotlin
   private const val BASE_URL = "https://your-deployed-backend.com/"
   ```
   Then rebuild APK

4. **Update backend CORS**
   ```
   CORS_ORIGINS=https://your-deployed-backend.com,https://your-web-domain.com
   ```

---

## 📞 Quick Reference

| Component | Local Dev | Cloud |
|-----------|-----------|-------|
| **Backend** | `http://localhost:3000` | `https://backend.example.com` |
| **Web App** | `http://localhost:3000` | `https://web.example.com` |
| **Android (Emulator)** | `http://10.0.2.2:3000` | `https://backend.example.com` |
| **Android (Physical)** | `http://192.168.1.X:3000` | `https://backend.example.com` |

---

## ✅ You're All Set!

**Next Step**: Update `.env` with Supabase credentials and start the backend!

```bash
cd backend
npm run dev
```

Then in another terminal:
```bash
cd web
npm start
```

Good luck! 🚀
