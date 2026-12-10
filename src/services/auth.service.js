// [BACKEND-SERVICE] Business logic for user registration and login (MySQL Transaction + bcrypt + JWT).
// KEYWORDS: service, auth, register, login, bcrypt, jwt, sequelize, transaction
const { db } = require('../models');
const { Op } = require('sequelize');
const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');

class AuthService {
  // [REGISTER-LOGIC] Checks duplicate email/username inside a DB transaction, hashes password, and saves user.
  // KEYWORDS: register, transaction, bcrypt, hash, duplicate-check
  static async register(data) {
    const t = await db.sequelize.transaction();

    try {
      const existingUser = await db.Account.findOne({
        where: {
          [Op.or]: [
            { email: data.email },
            { username: data.username }
          ]
        },
        transaction: t,
        lock: true 
      });

      if (existingUser) {
        if (existingUser.email === data.email) {
          throw new Error('Email sudah digunakan');
        }
        if (existingUser.username === data.username) {
          throw new Error('Username sudah digunakan');
        }
      }

      // Never store plain-text passwords; hash with salt rounds = 10.
      const hashedPassword = await bcrypt.hash(data.password, 10);

      const user = await db.Account.create({
        username: data.username,
        email: data.email,
        password: hashedPassword
      }, { transaction: t });

      await t.commit();

      // Strip password hash before returning user data to the client.
      const userJson = user.toJSON();
      delete userJson.password;
      return userJson;

    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  // [LOGIN-LOGIC] Verifies user email & bcrypt password, then signs a 1-day JWT token.
  // KEYWORDS: login, jwt, token, bcrypt-compare, authentication
  static async login(email, password) {
    const user = await db.Account.findOne({ where: { email } });
    if (!user) throw new Error('User tidak ditemukan');

    const isMatch = await bcrypt.compare(password, user.password);
    if (!isMatch) throw new Error('Password salah');

    // Sign JWT token containing user id & username, valid for 1 day.
    const token = jwt.sign(
      { id: user.id, username: user.username },
      process.env.JWT_SECRET,
      { expiresIn: '1d' }
    );

    return { token, user: { id: user.id, username: user.username } };
  }
}

module.exports = AuthService;