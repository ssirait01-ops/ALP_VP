const DAY_NAMES = ['SUNDAY', 'MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'];
const MS_PER_DAY = 24 * 60 * 60 * 1000;

function parse(dateText) {
  return new Date(`${dateText}T00:00:00Z`);
}

function format(date) {
  return date.toISOString().slice(0, 10);
}

function addDays(dateText, days) {
  return format(new Date(parse(dateText).getTime() + days * MS_PER_DAY));
}

function dayOfWeek(dateText) {
  return DAY_NAMES[parse(dateText).getUTCDay()];
}

/** Senin pada minggu yang sama dengan [dateText]. */
function mondayOf(dateText) {
  const day = parse(dateText).getUTCDay();
  const offset = day === 0 ? -6 : 1 - day;
  return addDays(dateText, offset);
}

function compare(a, b) {
  return a < b ? -1 : a > b ? 1 : 0;
}

/** Tanggal hari ini menurut jam lokal server. */
function today() {
  const now = new Date();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  return `${now.getFullYear()}-${month}-${day}`;
}

function daysInMonth(year, month) {
  return new Date(Date.UTC(year, month, 0)).getUTCDate();
}

module.exports = { parse, format, addDays, dayOfWeek, mondayOf, compare, today, daysInMonth };
