const express = require('express');
const { wrap } = require('../middleware/errors');
const { requireAuth } = require('../middleware/auth');
const users = require('../controllers/userController');

const router = express.Router();

router.get('/me', requireAuth, wrap(users.me));
router.patch('/me', requireAuth, wrap(users.updateMe));
router.get('/users/:username', requireAuth, wrap(users.showByUsername));

module.exports = router;
