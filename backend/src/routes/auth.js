const express = require('express');
const { wrap } = require('../middleware/errors');
const auth = require('../controllers/authController');

const router = express.Router();

router.post('/register', wrap(auth.register));
router.post('/login', wrap(auth.login));

module.exports = router;
