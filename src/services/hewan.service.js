// [BACKEND-SERVICE] Business logic & Sequelize CRUD queries for the Hewan MySQL table.
// KEYWORDS: service, hewan, crud, sequelize, transaction, mysql
const { db } = require('../models');

class HewanService {
  // [CRUD-CREATE] Inserts a new livestock row inside a DB transaction.
  static async create(payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await db.Hewan.create(payload, { transaction: t });
      
      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  // [CRUD-READ-ALL] Returns all livestock ordered newest-first.
  static async getAll() {
    return await db.Hewan.findAll({
      order: [['createdAt', 'DESC']]
    });
  }

  // [CRUD-READ-ONE] Finds livestock by primary key (id) or throws not-found error.
  static async getById(id, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) throw new Error('Hewan tidak ditemukan');
    return hewan;
  }

  // [CRUD-UPDATE] Finds existing livestock and updates its fields inside a transaction.
  static async update(id, payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t); 
      
      const updatedHewan = await hewan.update(payload, { transaction: t });
      
      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  // [CRUD-DELETE] Finds existing livestock and removes it inside a transaction.
  static async delete(id) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      await hewan.destroy({ transaction: t });
      
      await t.commit();
      return { message: 'Data hewan berhasil dihapus' };
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }
}

module.exports = HewanService;