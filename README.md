# CalceLetrix

An Android application for estimating monthly electricity bills based on tiered block tariffs and rebate percentages. 

---

## Features

- **Bill Calculation:** Calculates electricity charges based on tiered block rates (1 – 1000 kWh).
- **Rebate Slider:** Select rebate percentage between 0% and 5% using an interactive slider.
- **Immediate Results:** Displays total charges and final cost on the same screen.
- **Local Database:** Saves calculation history using SQLite/Room.
- **History View:** Displays saved records by month and final cost in a list.
- **CRUD Functionality:** Allows viewing details, editing, and deleting past records.
- **Custom UI:** Custom pastel color theme and styled interface elements.
- **About Page:** Contains developer information and application instructions.

---

## Tariff Rates

| Block (kWh) | Rate (sen / kWh) |
| :--- | :--- |
| First 200 kWh (1 - 200) | 21.8 sen |
| Next 100 kWh (201 - 300) | 33.4 sen |
| Next 300 kWh (301 - 600) | 51.6 sen |
| Next 400 kWh (601 - 1000) | 54.6 sen |

---

## Developer Details

- **Name:** [Your Name]
- **Student ID:** [Your Student ID]
- **Course:** Mobile Technology
- **YouTube Demo:** [Video Link](YOUR_YOUTUBE_LINK)

---

## Instructions

1. Select the billing month from the dropdown menu.
2. Enter the electricity units consumed (1 – 1000 kWh).
3. Adjust the slider to set the rebate percentage (0% – 5%).
4. Click **Calculate** to view the total charges and final cost.
5. Click **Save** to store the calculation in the database.
