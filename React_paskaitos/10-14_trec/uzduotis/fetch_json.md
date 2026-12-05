**Tarkime, turite failą `duomenys.json`:**

```json
[
  { "id": 1, "vardas": "Jonas", "amzius": 25 },
  { "id": 2, "vardas": "Ona", "amzius": 30 }
]
```

**1 variantas: su `async/await` (rekomenduojamas)**

```javascript
async function gautiDuomenis() {
  try {
    const atsakymas = await fetch('duomenys.json');

    if (!atsakymas.ok) {
      throw new Error(`HTTP klaida: ${atsakymas.status}`);
    }

    const duomenys = await atsakymas.json();
    console.log(duomenys);

    duomenys.forEach(asmuo => {
      console.log(`${asmuo.vardas} – ${asmuo.amzius} m.`);
    });
  } catch (klaida) {
    console.error('Nepavyko nuskaityti JSON:', klaida);
  }
}

gautiDuomenis();
```

**2 variantas: su `.then()`**

```javascript
fetch('duomenys.json')
  .then(res => {
    if (!res.ok) throw new Error(`HTTP klaida: ${res.status}`);
    return res.json();
  })
  .then(duomenys => console.log(duomenys))
  .catch(klaida => console.error('Klaida:', klaida));
```

**Kaip duomenis parodyti puslapyje (HTML):**

```html
<ul id="sarasas"></ul>

<script>
  fetch('duomenys.json')
    .then(res => res.json())
    .then(duomenys => {
      const ul = document.getElementById('sarasas');
      duomenys.forEach(a => {
        const li = document.createElement('li');
        li.textContent = `${a.vardas} (${a.amzius})`;
        ul.appendChild(li);
      });
    });
</script>
```

