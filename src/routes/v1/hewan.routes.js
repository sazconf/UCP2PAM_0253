// [HEWAN-ROUTES] Protected CRUD endpoints for livestock; all routes require a valid JWT token.
// KEYWORDS: routes, hewan, crud, protected, auth-middleware, rest-api
const express = require('express');
const router = express.Router();
const hewanController = require('../../controllers/hewan.controller');
const authMiddleware = require('../../middlewares/auth.middleware');

// Apply JWT verification middleware to every /hewan/* route below.
router.use(authMiddleware);

router.get('/', hewanController.getMany);      // Read all
router.get('/:id', hewanController.getOne);    // Read by ID
router.post('/', hewanController.create);      // Create
router.put('/:id', hewanController.update);    // Update
router.delete('/:id', hewanController.remove); // Delete

module.exports = router;