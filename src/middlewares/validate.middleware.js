// [VALIDATION-MIDDLEWARE] Collects express-validator errors and returns HTTP 400 before reaching the controller.
// KEYWORDS: middleware, validation, express-validator, 400, errors
const { validationResult } = require('express-validator');

const validate = (req, res, next) => {
  const errors = validationResult(req);
  if (!errors.isEmpty()) {
    return res.status(400).json({ success: false, errors: errors.array() });
  }
  next();
};

module.exports = validate;