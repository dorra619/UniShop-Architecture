DROP TABLE IF EXISTS reservation;
DROP TABLE IF EXISTS produit;

CREATE TABLE produit (
  id INT PRIMARY KEY,
  nom VARCHAR(120) NOT NULL,
  description VARCHAR(255),
  prix DECIMAL(10,2) NOT NULL,
  categorie VARCHAR(80) NOT NULL,
  stock INT NOT NULL
);

CREATE TABLE reservation (
  commande_ref VARCHAR(100) PRIMARY KEY,
  produit_id INT NOT NULL,
  quantite INT NOT NULL,
  stock_restant INT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
