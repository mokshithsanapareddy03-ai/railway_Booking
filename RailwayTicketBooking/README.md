# Railway Ticket Booking Simulator

A menu-driven Java 17 console application with local file persistence. No libraries or database setup are required.

## Run

Install a JDK version 17 or later. Open a terminal in the extracted RailwayTicketBooking directory.

Windows PowerShell

```powershell
New-Item -ItemType Directory -Force out
javac --release 17 -d out (Get-ChildItem src/*.java | ForEach-Object FullName)
java -cp out Main
```

macOS or Linux

```sh
mkdir -p out
javac --release 17 -d out src/*.java
java -cp out Main
```

The program creates railway-data.ser in the current directory on first run and adds sample records. Changes are saved after each successful operation. Keep the file to retain your records. To start over, close the application and remove that file yourself. Only load data files created by this application from trusted sources.

## Using the menu

Register a passenger first, then choose Book Railway Ticket and enter the passenger ID and train ID. Sample passengers are P1 (Asha Rao) and P2 (Ravi Shah). Sample trains are T1 (Delhi to Jaipur, 2 seats) and T2 (Mumbai to Goa, 40 seats). Each train represents one fixed journey. There are no departure dates in this simulator.

Each booking costs a flat 100.00 units. A confirmed cancellation refunds the full fare. Cancelling a waiting booking refunds zero. When a seat becomes free, the oldest waiting booking on that train is promoted automatically. Allocate Seat retries the oldest waiting booking when a seat is free. Seat numbers are unique within a coach.

Example session (selected output)

```text
Choose option: 7
Registered passenger ID: P1
Train ID: T1
B1 | train T1 | 2026-12-21 | CONFIRMED | seat C1-1 (Standard) | fare 100.00
Choose option: 9
Booking ID: B1
C1 | booking B1 | 2026-12-21 | refund 100.00
```

Dates reflect the current local date. The train list is printed before the train prompt.

## Classes and relationships

- Passenger stores validated personal details and can be referenced by many bookings.
- Train owns a fixed list of Seat objects. It provides route matching and availability.
- Seat tracks its coach, number, type and occupancy. Allocation and release are controlled by booking operations.
- Booking associates a passenger and train with a date, status and optional seat. Confirmed bookings have one seat.
- Cancellation records the cancellation of a booking and its refund.
- RailwayReservationSystem manages collections, unique identifiers, FIFO waiting lists, business rules and persistence.
- Main handles console input, menus and readable error messages.

Encapsulation keeps state private and exposes controlled operations. Train and Seat demonstrate composition. The system aggregates registered passengers, trains and bookings. Booking associates a passenger with a train and seat. The program uses concrete classes because these entities do not need an artificial inheritance hierarchy. Standard Java interfaces and implementations provide polymorphism in collection and stream operations.

## Rules

Passenger and train IDs are unique and case-sensitive. Booking and cancellation IDs are generated sequentially and persisted. A train's seat count is fixed at creation. A seat cannot be allocated twice. Confirmed bookings own a seat and cancelled bookings release it. Waiting bookings hold no seat. Only one cancellation is allowed per booking. Invalid input and missing IDs produce an error and return to the menu. Storage failures stop the program and are reported.

## Scope

This is a single-user console simulator. It uses Java object serialization for local persistence and is not intended for concurrent use or production reservations.

