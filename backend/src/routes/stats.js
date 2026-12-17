const express = require('express');
const { wrap } = require('../middleware/errors');
const { requireAuth } = require('../middleware/auth');
const stats = require('../controllers/statsController');

const router = express.Router();
router.use(requireAuth);

router.get('/progress', wrap(stats.progressStats));
router.get('/streak', wrap(stats.streakStats));
router.get('/points', wrap(stats.pointStats));
router.get('/calendar', wrap(stats.calendar));

module.exports = router;
