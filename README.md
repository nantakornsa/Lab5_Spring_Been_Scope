# Coffee Menu Service

REST API สำหรับจัดการเมนูกาแฟ (เพิ่ม / ดู / แก้ไข / ลบ) — เก็บข้อมูลใน memory ด้วย `List<Coffee>`
ทำสำหรับวิชา CP353002 — Principles of Software Design and Development

## โครงสร้างโปรเจกต์ (Layered Design)

```
src/main/java/com/example/coffeemenu/
├── CoffeeMenuApplication.java     # entry point
├── model/
│   └── Coffee.java                # ข้อมูล: id, name, price
├── service/
│   └── CoffeeService.java         # logic + List<Coffee> ใน memory
└── controller/
    └── CoffeeController.java      # รับ HTTP request แล้วเรียก Service เท่านั้น
```

Controller **ไม่เก็บข้อมูลเอง** — เรียกผ่าน `CoffeeService` ทุกครั้ง

## วิธีรัน

ต้องมี Java 17+ และ Maven ติดตั้งไว้แล้ว

```bash
mvn spring-boot:run
```

แอปจะรันที่ `http://localhost:8080` และมีข้อมูลตัวอย่าง 2 รายการ (Espresso, Latte) ให้ทดสอบทันที

## ตัวอย่างการเรียก API (curl)

### 1. GET /coffees — ดูเมนูทั้งหมด
```bash
curl http://localhost:8080/coffees
```
```json
[
  { "id": 1, "name": "Espresso", "price": 45.0 },
  { "id": 2, "name": "Latte",    "price": 55.0 }
]
```

### 2. GET /coffees/{id} — ดูเมนู 1 รายการ
```bash
curl http://localhost:8080/coffees/1
```
```json
{ "id": 1, "name": "Espresso", "price": 45.0 }
```
ถ้า id ไม่มีอยู่ → `404 Not Found`

### 3. POST /coffees — เพิ่มเมนูใหม่
```bash
curl -X POST http://localhost:8080/coffees \
     -H "Content-Type: application/json" \
     -d '{"name":"Cappuccino","price":60.0}'
```
```json
{ "id": 3, "name": "Cappuccino", "price": 60.0 }
```
สถานะ: `201 Created` (ระบบ gen id ต่อจากตัวสุดท้ายให้อัตโนมัติ)

### 4. PUT /coffees/{id} — แก้ไขเมนู
```bash
curl -X PUT http://localhost:8080/coffees/2 \
     -H "Content-Type: application/json" \
     -d '{"name":"Latte","price":50.0}'
```
```json
{ "id": 2, "name": "Latte", "price": 50.0 }
```

### 5. DELETE /coffees/{id} — ลบเมนู
```bash
curl -X DELETE http://localhost:8080/coffees/3
```
สถานะ: `200 OK` (ถ้า id ไม่มีอยู่ → `404 Not Found`)

### Bonus: GET /coffees/search?name=... — ค้นหาตามชื่อ
```bash
curl "http://localhost:8080/coffees/search?name=latte"
```
```json
[ { "id": 2, "name": "Latte", "price": 50.0 } ]
```
ค้นหาแบบ case-insensitive และ match บางส่วนของชื่อได้

## หมายเหตุ (Notes)

- ถ้า POST/PUT แล้วเจอ `415 Unsupported Media Type` → ลืมใส่ header `Content-Type: application/json`
- id ของเมนูใหม่ gen อัตโนมัติด้วย `AtomicLong` (นับต่อจากตัวสุดท้ายเสมอ ไม่ชนกัน)
- id ที่หาไม่เจอ (GET/PUT/DELETE) จะได้ `404 Not Found` แทนที่จะ error หรือคืนค่าว่าง
- ข้อมูลทั้งหมดอยู่ใน memory เท่านั้น → **หายเมื่อแอปหยุดทำงานหรือ restart**
