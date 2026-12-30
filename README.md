# Medication Dispenser

A simple way to track your medication using a REST API and an Arduino. :robot: :pill:

- [x] Started the project. :heavy_check_mark:
- [x] Arduino System do dispense medication. :heavy_check_mark:
- [x] Read info from serial port and save to database. :heavy_check_mark:
- [x] Backend that fetches data from the database. :heavy_check_mark:
- [x] Create Docker environments for API and database. :heavy_check_mark:
- [ ] Frontend that fetches data from the backend. :x:
- [ ] Create Docker environment for frontend. :x:

![System Architecture](medication_dispenser.png)

## Running the API

```sh
cd api
cp .env.example .env
docker compose up --build
```

The API listens on `http://localhost:8080/api`. Create a user, a medicine and a prescription, then set the prescription
id in `arduino_system/identifications.yaml`. If the API runs on another machine, change the `api` address in
`arduino_system/cfg/configs.yaml`.
