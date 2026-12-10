// [CONTROLLER] Handles HTTP req/res for livestock CRUD and delegates DB operations to HewanService.
// KEYWORDS: controller, hewan, crud, req-res, http-status
const HewanService = require('../services/hewan.service');

// GET /api/v1/hewan
exports.getMany = async (req, res) => {
  try {
    const data = await HewanService.getAll();
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// GET /api/v1/hewan/:id
exports.getOne = async (req, res) => {
  try {
    const data = await HewanService.getById(req.params.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    res.status(404).json({ success: false, message: err.message });
  }
};

// POST /api/v1/hewan
exports.create = async (req, res) => {
  try {
    const data = await HewanService.create(req.body);
    res.status(201).json({ success: true, message: 'Data berhasil ditambahkan!', data });
  } catch (err) {
    res.status(400).json({ success: false, message: err.message });
  }
};

// PUT /api/v1/hewan/:id
exports.update = async (req, res) => {
  try {
    const data = await HewanService.update(req.params.id, req.body);
    res.json({ success: true, message: 'Update berhasil', data });
  } catch (err) {
    res.status(400).json({ success: false, message: err.message });
  }
};

// DELETE /api/v1/hewan/:id
exports.remove = async (req, res) => {
  try {
    const result = await HewanService.delete(req.params.id);
    res.json({ success: true, ...result });
  } catch (err) {
    res.status(400).json({ success: false, message: err.message });
  }
};