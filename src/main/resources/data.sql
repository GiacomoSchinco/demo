-- Strutture di esempio: 3 località con 2 strutture ciascuna (punto 3a).
-- Idempotente: gli id li assegna l'identity, il WHERE NOT EXISTS evita duplicati al riavvio.

INSERT INTO struttura (nome, localita, tipo, fascia, servizi)
SELECT 'Hotel Bellavista', 'Roma', 'hotel', 4, 'parcheggio;piscina;palestra'
WHERE NOT EXISTS (SELECT 1 FROM struttura WHERE nome = 'Hotel Bellavista');

INSERT INTO struttura (nome, localita, tipo, fascia, servizi)
SELECT 'B&B Trastevere', 'Roma', 'b&b', 2, 'colazione inclusa;wi-fi'
WHERE NOT EXISTS (SELECT 1 FROM struttura WHERE nome = 'B&B Trastevere');

INSERT INTO struttura (nome, localita, tipo, fascia, servizi)
SELECT 'Residence Verdi', 'Milano', 'appartamento', 3, 'parcheggio;lavanderia'
WHERE NOT EXISTS (SELECT 1 FROM struttura WHERE nome = 'Residence Verdi');

INSERT INTO struttura (nome, localita, tipo, fascia, servizi)
SELECT 'Hotel Duomo', 'Milano', 'hotel', 5, 'piscina;centro benessere;sala riunioni'
WHERE NOT EXISTS (SELECT 1 FROM struttura WHERE nome = 'Hotel Duomo');

INSERT INTO struttura (nome, localita, tipo, fascia, servizi)
SELECT 'Hotel Arno', 'Firenze', 'hotel', 4, 'parcheggio;wi-fi'
WHERE NOT EXISTS (SELECT 1 FROM struttura WHERE nome = 'Hotel Arno');

INSERT INTO struttura (nome, localita, tipo, fascia, servizi)
SELECT 'Appartamenti Ponte Vecchio', 'Firenze', 'appartamento', 1, 'wi-fi'
WHERE NOT EXISTS (SELECT 1 FROM struttura WHERE nome = 'Appartamenti Ponte Vecchio');

INSERT INTO appartamento (numero, piano, tipo, metri, servizi, prezzo, struttura_id)
SELECT '101', 0, 'doppia con letti singoli', 28.50, 'colazione inclusa', 89.00, s.id
FROM struttura s
WHERE s.nome = 'Hotel Bellavista'
  AND NOT EXISTS (SELECT 1 FROM appartamento a WHERE a.numero = '101');

INSERT INTO appartamento (numero, piano, tipo, metri, servizi, prezzo, struttura_id)
SELECT '102', 1, 'deluxe matrimoniale', 32.00, 'colazione inclusa;mezza pensione', 120.00, s.id
FROM struttura s
WHERE s.nome = 'Hotel Bellavista'
  AND NOT EXISTS (SELECT 1 FROM appartamento a WHERE a.numero = '102');

INSERT INTO appartamento (numero, piano, tipo, metri, servizi, prezzo, struttura_id)
SELECT '201', 0, 'matrimoniale', 22.00, 'colazione inclusa', 75.00, s.id
FROM struttura s
WHERE s.nome = 'B&B Trastevere'
  AND NOT EXISTS (SELECT 1 FROM appartamento a WHERE a.numero = '201');

INSERT INTO appartamento (numero, piano, tipo, metri, servizi, prezzo, struttura_id)
SELECT 'A1', 0, 'executive', 45.00, 'pensione completa', 150.00, s.id
FROM struttura s
WHERE s.nome = 'Residence Verdi'
  AND NOT EXISTS (SELECT 1 FROM appartamento a WHERE a.numero = 'A1');

INSERT INTO appartamento (numero, piano, tipo, metri, servizi, prezzo, struttura_id)
SELECT 'A2', 2, 'junior suite', 60.00, 'nessuno', 180.00, s.id
FROM struttura s
WHERE s.nome = 'Residence Verdi'
  AND NOT EXISTS (SELECT 1 FROM appartamento a WHERE a.numero = 'A2');

INSERT INTO appartamento (numero, piano, tipo, metri, servizi, prezzo, struttura_id)
SELECT 'D1', 3, 'junior suite', 40.00, 'pensione completa', 210.00, s.id
FROM struttura s
WHERE s.nome = 'Hotel Duomo'
  AND NOT EXISTS (SELECT 1 FROM appartamento a WHERE a.numero = 'D1');

INSERT INTO appartamento (numero, piano, tipo, metri, servizi, prezzo, struttura_id)
SELECT 'F1', 1, 'doppia con letti singoli', 26.00, 'colazione inclusa', 95.00, s.id
FROM struttura s
WHERE s.nome = 'Hotel Arno'
  AND NOT EXISTS (SELECT 1 FROM appartamento a WHERE a.numero = 'F1');
