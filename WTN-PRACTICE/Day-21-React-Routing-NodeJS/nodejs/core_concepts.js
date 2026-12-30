// Exercise 5: Node.js Modules, Buffers, Streams, and File System (fs)
const fs = require('fs');
const path = require('path');

console.log('=== 1. Node Module Info ===');
console.log('Node version:', process.version, '| Platform:', process.platform);

console.log('\n=== 2. Buffer Demo ===');
const buf = Buffer.from('Wipro TalentNext Student');
console.log('Buffer Hex:', buf.toString('hex'));
console.log('Buffer UTF-8:', buf.toString('utf8'), '| Byte length:', buf.length);

console.log('\n=== 3. File System (fs) Demo ===');
const dataFile = path.join(__dirname, 'sample-students.json');
fs.writeFileSync(dataFile, JSON.stringify([{ id: 101, name: 'Aarav Sharma', marks: 91 }], null, 2));
console.log('Wrote file:', path.basename(dataFile));
console.log('Read file content:', fs.readFileSync(dataFile, 'utf8'));

console.log('\n=== 4. Readable Stream Demo ===');
const stream = fs.createReadStream(dataFile, { encoding: 'utf8', highWaterMark: 32 });
let chunks = 0;
stream.on('data', (chunk) => { chunks++; process.stdout.write(`[Chunk ${chunks}] ${chunk.replace(/\n/g, ' ')} `); });
stream.on('end', () => console.log(`\nStream finished in ${chunks} chunk(s).`));
