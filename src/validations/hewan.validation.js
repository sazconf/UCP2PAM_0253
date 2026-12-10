// [VALIDATION-RULES] Defines express-validator rules for livestock CRUD payloads and :id route params.
// KEYWORDS: validation, hewan, crud, express-validator, sanitize
const { body, param } = require('express-validator');

// Shared body rules for POST /hewan (Create) and PUT /hewan/:id (Update).
const hewanPayloadRules = [
  body('nama')
    .trim()
    .notEmpty().withMessage('Nama hewan wajib diisi')
    .isLength({ min: 2 }).withMessage('Nama hewan minimal 2 karakter'),
  body('jenis')
    .trim()
    .notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .notEmpty().withMessage('Harga wajib diisi')
    .isInt({ gt: 0 }).withMessage('Harga harus berupa angka bulat lebih dari 0'),
  body('tanggal_lahir')
    .customSanitizer((val) => (typeof val === 'string' && val.trim() === '' ? null : val))
    .optional({ values: 'null' })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal salah (YYYY-MM-DD)')
    .custom((val) => {
      const now = new Date();
      const todayIso = [
        now.getFullYear(),
        String(now.getMonth() + 1).padStart(2, '0'),
        String(now.getDate()).padStart(2, '0'),
      ].join('-');
      if (val > todayIso) {
        throw new Error('Tanggal lahir tidak boleh di masa depan');
      }
      return true;
    }),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual'])
    .withMessage("Status harus 'tersedia' atau 'terjual'"),
];

exports.hewanIdParam = [
  param('id')
    .isInt({ gt: 0 })
    .withMessage('ID hewan harus berupa angka bulat positif'),
];

exports.createHewan = hewanPayloadRules;
exports.updateHewan = [...exports.hewanIdParam, ...hewanPayloadRules];