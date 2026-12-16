const config = require('./config');
const app = require('./app');

// 0.0.0.0 supaya HP asli di Wi-Fi yang sama juga bisa mengakses server ini.
app.listen(config.port, '0.0.0.0', () => {
  console.log(`ALP backend jalan di http://localhost:${config.port}`);
  console.log('Dari emulator Android, pakai http://10.0.2.2:' + config.port);
});
