const express = require('express');
const cors = require('cors');
const { notFound, errorHandler } = require('./middleware/errors');

const app = express();

app.use(cors());
app.use(express.json({ limit: '1mb' }));

app.get('/api/health', (req, res) => {
  res.json({ status: 'ok', time: new Date().toISOString() });
});

app.use('/api/auth', require('./routes/auth'));
app.use('/api', require('./routes/users')); // /api/me dan /api/users/:username
app.use('/api/schedules', require('./routes/schedules'));
app.use('/api/workouts', require('./routes/workouts'));
app.use('/api/stats', require('./routes/stats'));
app.use('/api/friends', require('./routes/friends'));

app.use(notFound);
app.use(errorHandler);

module.exports = app;
