// [BACKEND-ENTRY] Main Express server entry point: configures JSON parsing, /health, /api/v1 routes, DB sync, and port listening.
// KEYWORDS: express, server, entrypoint, port, health, api-v1
const express = require('express');
const { connectDB, db } = require('./models');
const routes = require('./routes/v1');
require('dotenv').config();

const app = express();

// [MIDDLEWARE] Automatically parses incoming JSON request bodies into req.body.
// KEYWORDS: express-json, middleware, body-parser
app.use(express.json());

// [HEALTH-CHECK] Tests MySQL connection via Sequelize so we can verify the backend and DB are alive.
// KEYWORDS: health, mysql, sequelize, authenticate
app.get('/health', async (req, res) => {
  try {
    await db.sequelize.authenticate();
    
    res.status(200).json({
      status: 'UP',
      message: 'Server and Database are running smoothly',
      timestamp: new Date().toISOString(),
      database: 'Connected'
    });
  } catch (error) {
    res.status(503).json({
      status: 'DOWN',
      message: 'Database connection failed',
      timestamp: new Date().toISOString(),
      error: error.message
    });
  }
});

// [API-ROUTER] Mounts all v1 endpoints (/auth/* and /hewan/*) under /api/v1.
// KEYWORDS: router, api-v1, endpoints
app.use('/api/v1', routes);
connectDB();

const PORT = process.env.PORT;
app.listen(PORT, () => {
  console.log(`Server running on port ${PORT}`);
});