# รายงานผลทดสอบ — Coffee Menu Service

## 1. ผลการทดสอบ 5 Endpoint

> ⚠️ ส่วนนี้ต้องรัน `mvn spring-boot:run` แล้วยิงจริงด้วย curl/Postman แล้วแคปหน้าจอแปะแทนตารางด้านล่าง
> ผลลัพธ์ที่ควรได้ (อ้างอิงจาก README.md) มีดังนี้:

| # | Endpoint | Request | ผลลัพธ์ที่คาดหวัง | Status |
|---|----------|---------|-------------------|--------|
| 1 | GET /coffees | - | รายการเมนูทั้งหมด (เริ่มต้น 2 รายการ) | 200 OK |
| 2 | GET /coffees/1 | - | `{"id":1,"name":"Espresso","price":45.0}` | 200 OK |
| 3 | POST /coffees | `{"name":"Cappuccino","price":60.0}` | เมนูใหม่พร้อม id ที่ gen ให้ | 201 Created |
| 4 | PUT /coffees/2 | `{"name":"Latte","price":50.0}` | เมนู id 2 ราคาเปลี่ยนเป็น 50.0 | 200 OK |
| 5 | DELETE /coffees/3 | - | เมนู id 3 ถูกลบ เหลือ 2 รายการ | 200 OK |

*[แทรกภาพแคปผลจริงตรงนี้]*

## 2. คำตอบ Discussion

**2.1 HTTP method แต่ละตัวต่างกันอย่างไร**

GET ใช้ดึงข้อมูลโดยไม่เปลี่ยนแปลงอะไร (เช่น `GET /coffees` ดูเมนูทั้งหมด) POST ใช้สร้างข้อมูลใหม่ (เช่น `POST /coffees` เพิ่ม Cappuccino) PUT ใช้แก้ไขข้อมูลที่มีอยู่แล้วทั้งก้อน (เช่น `PUT /coffees/2` เปลี่ยนราคา Latte) และ DELETE ใช้ลบข้อมูล (เช่น `DELETE /coffees/3`) ความต่างหลักคือ GET ไม่มีผลข้างเคียง (safe) ส่วน POST/PUT/DELETE เปลี่ยนสถานะข้อมูลใน server

**2.2 ทำไมต้องแยก Controller กับ Service**

Controller มีหน้าที่แค่รับ request และคืน response ส่วน Service เก็บ logic และข้อมูลจริง การแยกแบบนี้ทำให้แต่ละชั้นมีความรับผิดชอบเดียว (single responsibility) ถ้าจะเปลี่ยนวิธีเก็บข้อมูลในอนาคต เช่น จาก List ใน memory เป็นฐานข้อมูลจริง ก็แก้แค่ Service โดยไม่ต้องแตะ Controller เลย และยังทำให้เขียน test หรือใช้ Service ซ้ำจากที่อื่นได้ง่ายขึ้นเมื่อโปรแกรมโตขึ้น

**2.3 ข้อมูลใน List หายไปตอนไหน**

ข้อมูลที่เก็บใน `List<Coffee>` อยู่ใน memory ของโปรเสสเท่านั้น เมื่อแอปหยุดทำงานหรือ restart (เช่น กด Ctrl+C หรือ deploy ใหม่) ข้อมูลทั้งหมดจะหายไปทันที เพราะไม่มีการเขียนลง disk ถ้าอยากให้ข้อมูลไม่หาย แนวคิดคือต้องเปลี่ยนไปเก็บในที่ที่มีอยู่ถาวร (persistent storage) เช่น ฐานข้อมูล (MySQL, PostgreSQL) ผ่าน Spring Data JPA หรืออย่างน้อยที่สุดคือเขียนข้อมูลลงไฟล์บน disk

**2.4 Annotation แต่ละตัวทำหน้าที่อะไร**

`@RestController` บอก Spring ว่าคลาสนี้เป็น controller ที่คืนค่าเป็น JSON โดยตรง (ไม่ใช่ view/HTML) `@GetMapping`/`@PostMapping` ผูก method เข้ากับ HTTP method และ path ที่กำหนด (เช่น GET หรือ POST ที่ `/coffees`) `@PathVariable` ใช้ดึงค่าจากส่วนของ URL เช่น `{id}` ใน `/coffees/{id}` มาเป็น parameter ในเมธอด และ `@RequestBody` ใช้แปลง JSON ที่ส่งมาใน request body ให้กลายเป็น object ของ Java (เช่น `Coffee`) โดยอัตโนมัติ
