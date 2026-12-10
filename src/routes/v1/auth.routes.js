// [AUTH-ROUTES] Public authentication endpoints: POST /register and POST /login (both with validation).
// KEYWORDS: routes, auth, register, login, public, validation
const express = require('express');
const router = express.Router();
const authController = require('../../controllers/auth.controller');
const authVal = require('../../validations/auth.validation');
const validate = require('../../middlewares/validate.middleware');

router.post('/register', authVal.register, validate, authController.register);
router.post('/login', authVal.login, validate, authController.login);

module.exports = router;