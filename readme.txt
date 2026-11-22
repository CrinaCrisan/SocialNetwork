Laborator 5

Baza de date
Baza de date se numește socialnetwork și are două tabele:
- users(id, first_name, last_name)
  id-ul este BIGINT GENERATED ALWAYS AS IDENTITY, deci îl generează baza de
  date, nu aplicația.

- friendships(id1, id2, friends_from)
  Cheia primară este (id1, id2) și am pus CHECK (id1 < id2), ca prietenia
  dintre 1 și 2 să existe o singură dată (nu și ca 2-1). id1 și id2 sunt chei
  străine către users(id).

Ștergerea unui utilizator: CASCADE sau ștergere în service
Am folosit ambele variante, dar rolul lor este diferit:
1. În service (NetworkService.removeUser) șterg explicit prieteniile
   utilizatorului, apoi utilizatorul. Am ales asta pentru că aplicația poate
   rula și cu repository.type=FILE sau MEMORY, iar acolo nu există nicio
   cascadă. Dacă m-aș baza doar pe baza de date, prieteniile unui utilizator
   șters ar rămâne în fișier/memorie și datele ar deveni incorecte.
2. În schemă am păstrat și ON DELETE CASCADE, ca plasă de siguranță: dacă
   cineva șterge un utilizator direct din pgAdmin, prieteniile lui dispar și
   nu rămân referințe către un id care nu mai există.


Cum am făcut repository-urile
- UserDbRepository și FriendshipDbRepository implementează Repository<ID, E>.
- Conexiunea se face cu DriverManager.getConnection(url, user, password),
  iar Connection, PreparedStatement și ResultSet sunt deschise în
  try-with-resources.
- Toate interogările folosesc PreparedStatement cu ?, nu concatenez
  valori în textul SQL. Din cauza asta, un nume ca  '); DROP TABLE users; --
  se salvează ca text obișnuit și nu strică tabela.
- Pentru user, id-ul generat de baza de date se citește cu
  RETURN_GENERATED_KEYS și se setează pe obiect.
- update pentru un id inexistent întoarce entitatea (când executeUpdate()
  întoarce 0), delete întoarce entitatea ștearsă, argumentele null aruncă
  IllegalArgumentException, iar validarea se face înainte de save și update.

Tratarea excepțiilor
SQLException este împachetată în RepositoryException. Interfața prinde
RepositoryException și afișează doar mesajul, fără stack trace.