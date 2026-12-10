// [HEWAN-ROUTES] Protected CRUD endpoints for livestock; all routes require JWT auth + input validation.
// KEYWORDS: routes, hewan, crud, protected, auth-middleware, validation, rest-api
const express = require('express');
const router = express.Router();
const hewanController = require('../../controllers/hewan.controller');
const authMiddleware = require('../../middlewares/auth.middleware');
const hewanVal = require('../../validations/hewan.validation');
const validate = require('../../middlewares/validate.middleware');

// Apply JWT verification middleware to every /hewan/* route below.
router.use(authMiddleware);

router.get('/', hewanController.getMany);                                      // Read all
router.get('/:id', hewanVal.hewanIdParam, validate, hewanController.getOne);   // Read by ID
router.post('/', hewanVal.createHewan, validate, hewanController.create);      // Create
router.put('/:id', hewanVal.updateHewan, validate, hewanController.update);    // Update
router.delete('/:id', hewanVal.hewanIdParam, validate, hewanController.remove);// Delete

module.exports = router;