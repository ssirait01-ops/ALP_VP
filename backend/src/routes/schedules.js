const express = require('express');
const { wrap } = require('../middleware/errors');
const { requireAuth } = require('../middleware/auth');
const schedules = require('../controllers/scheduleController');

const router = express.Router();
router.use(requireAuth);

router.get('/', wrap(schedules.list));
router.post('/', wrap(schedules.create));
router.get('/:id', wrap(schedules.show));
router.put('/:id', wrap(schedules.upsert));
router.patch('/:id/active', wrap(schedules.setActive));
router.delete('/:id', wrap(schedules.remove));

module.exports = router;
