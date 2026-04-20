const dotenv = require('dotenv');
dotenv.config();
const { supabase } = require('./config/supabase');

async function checkUsersSchema() {
    console.log("🔍 Checking Users Table Schema...");
    
    try {
        const { data: user, error: userError } = await supabase
            .from('users')
            .select('*')
            .limit(1);
        
        if (userError) {
            console.error("❌ users error:", userError.message);
        } else {
            console.log("✅ users exists. Sample columns:", Object.keys(user[0] || {}).join(', '));
        }

    } catch (error) {
        console.error("❌ General Error:", error.message);
    }
}

checkUsersSchema();
