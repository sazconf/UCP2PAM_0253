// [DB-REGISTRY] Registers all Sequelize models (Account, Hewan) and connects/syncs tables to MySQL.
// KEYWORDS: models, sequelize, sync, connectdb, mysql
const sequelize = require('../config/database');
const Account = require('./Account.model');
const Hewan = require('./Hewan.model');

const db = {};
db.sequelize = sequelize;
db.Account = Account;
db.Hewan = Hewan;

// [DB-CONNECT] Verifies DB credentials (authenticate) and creates missing tables (sync).
// KEYWORDS: authenticate, sync, database-init
const connectDB = async () => {
  try {
    await sequelize.authenticate();
    console.log('Database Connected...');
    
    await sequelize.sync();
    console.log('Database Syncronized!');
  } catch (error) {
    console.error('Connection Error:', error);
  }
};

module.exports = { db, connectDB };