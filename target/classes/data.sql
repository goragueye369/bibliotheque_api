-- Insertion d'auteurs
INSERT INTO auteurs (nom, prenom, nationalite) VALUES 
('Hugo', 'Victor', 'Française'),
('Rowling', 'J.K.', 'Britannique'),
('Orwell', 'George', 'Britannique'),
('Saint-Exupéry', 'Antoine de', 'Française');

-- Insertion de livres
INSERT INTO livres (titre, isbn, annee_publication, genre, disponible, auteur_id) VALUES 
('Les Misérables', '978-2070360028', 1862, 'ROMAN', true, 1),
('Harry Potter à l école des sorciers', '978-2070518428', 1997, 'FANTASY', true, 2),
('1984', '978-2070368226', 1949, 'SCIENCE_FICTION', true, 3),
('Le Petit Prince', '978-2070612758', 1943, 'ROMAN', false, 4);