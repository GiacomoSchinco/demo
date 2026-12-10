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
