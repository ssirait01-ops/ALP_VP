const express = require('express');
const { wrap } = require('../middleware/errors');
const { requireAuth } = require('../middleware/auth');
const workouts = require('../controllers/workoutController');

const router = express.Router();
router.use(requireAuth);

router.get('/', wrap(workouts.list));
router.post('/', wrap(workouts.create));

module.exports = router;
