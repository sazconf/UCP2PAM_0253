// [JWT-MIDDLEWARE] Guards protected routes by verifying the "Authorization: Bearer <token>" header.
// KEYWORDS: middleware, jwt, bearer, token, authorization, 401, 403
const jwt = require('jsonwebtoken');

const authMiddleware = (req, res, next) => {
  const authHeader = req.headers.authorization;
  
  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return res.status(401).json({ message: 'Akses ditolak, token tidak ada' });
  }

  const token = authHeader.split(' ')[1];

  try {
    // Verifies signature & expiry using JWT_SECRET, then attaches user payload to req.user.
    const decoded = jwt.verify(token, process.env.JWT_SECRET);
    req.user = decoded;
    next();
  } catch (error) {
    res.status(403).json({ message: 'Token tidak valid atau kadaluarsa' });
  }
};

module.exports = authMiddleware;