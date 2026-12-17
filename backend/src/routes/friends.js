const express = require('express');
const { wrap } = require('../middleware/errors');
const { requireAuth } = require('../middleware/auth');
const friends = require('../controllers/friendController');

const router = express.Router();
router.use(requireAuth);

router.get('/dashboard', wrap(friends.dashboard));
router.get('/search', wrap(friends.search));
router.post('/:username/follow', wrap(friends.follow));
router.delete('/:username/follow', wrap(friends.unfollow));

module.exports = router;
