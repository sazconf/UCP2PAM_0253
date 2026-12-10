// [ROUTES-V1] Aggregates /auth (public) and /hewan (protected) route groups under /api/v1.
// KEYWORDS: routes, v1, router, auth, hewan
const express = require('express');
const router = express.Router();

const authRoutes = require('./auth.routes');
const hewanRoutes = require('./hewan.routes');

router.use('/auth', authRoutes);
router.use('/hewan', hewanRoutes);

module.exports = router;