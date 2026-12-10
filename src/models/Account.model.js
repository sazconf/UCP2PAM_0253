// [ORM-MODEL] Defines the "Accounts" MySQL table (UUID primary key, unique username & email, hashed password).
// KEYWORDS: model, sequelize, account, user, uuid, mysql, table
const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const Account = sequelize.define('Account', {
  id: {
    type: DataTypes.UUID,
    defaultValue: DataTypes.UUIDV4,
    primaryKey: true
  },
  username: {
    type: DataTypes.STRING,
    allowNull: false,
    unique: true
  },
  password: {
    type: DataTypes.STRING,
    allowNull: false
  },
    email: {
    type: DataTypes.STRING,
    allowNull: false,
    unique: true
},
});

module.exports = Account;