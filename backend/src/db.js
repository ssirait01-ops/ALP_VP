const { PrismaClient } = require('@prisma/client');

// Satu instance dipakai bersama seluruh aplikasi.
module.exports = new PrismaClient();
