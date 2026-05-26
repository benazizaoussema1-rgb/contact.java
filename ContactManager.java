import java.io.*;
import java.util.*;


public class ContactManager implements GestionContact {

   
    
    private HashMap<Integer, Contact> contacts;

    
    private Scanner scanner;

    
    private static final String FICHIER_CSV = "contacts.csv";

    

    public ContactManager() {
        this.contacts = new HashMap<>();
        this.scanner  = new Scanner(System.in);
        chargerDonneesExemples(); // Données de démonstration au démarrage
    }

   
    
    private void chargerDonneesExemples() {
        Contact c1 = new Contact("Alice Martin",   "0612345678", "alice@gmail.com",  "Amis");
        Contact c2 = new Contact("Bob Dupont",     "0698765432", "bob@travail.com",  "Travail");
        Contact c3 = new Contact("Clara Bernard",  "0654321987", "clara@yahoo.fr",   "Famille");
        Contact c4 = new Contact("David Moreau",   "0677889900", "david@hotmail.com","Travail");
        contacts.put(c1.getIdContact(), c1);
        contacts.put(c2.getIdContact(), c2);
        contacts.put(c3.getIdContact(), c3);
        contacts.put(c4.getIdContact(), c4);
    }

    // ─────────────────────────────────────────────
    // AJOUTER un contact
    // ─────────────────────────────────────────────

    @Override
    public void ajouterContact(Contact contact) {
        contacts.put(contact.getIdContact(), contact);
        System.out.println("✅ Contact '" + contact.getNom() + "' ajouté avec l'ID " + contact.getIdContact());
    }

    /**
     * Demande les informations à l'utilisateur et crée le contact.
     */
    public void saisirEtAjouterContact() {
        System.out.println("\n── Ajout d'un nouveau contact ──");

        String nom = saisirChamp("Nom complet : ");

        String telephone = "";
        while (true) {
            try {
                telephone = saisirChamp("Téléphone   : ");
                // Validation via le setter de Personne
                Contact test = new Contact("test", telephone, "test@test.com", "Autre");
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("⚠️  " + e.getMessage());
            }
        }

        String email = "";
        while (true) {
            try {
                email = saisirChamp("Email       : ");
                Contact test = new Contact("test", telephone, email, "Autre");
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("⚠️  " + e.getMessage());
            }
        }

        System.out.println("Catégorie   : 1.Famille  2.Travail  3.Amis  4.Autre");
        String[] categories = {"Famille", "Travail", "Amis", "Autre"};
        int choixCat = lireEntier("Votre choix : ", 1, 4);
        String categorie = categories[choixCat - 1];

        Contact nouveau = new Contact(nom, telephone, email, categorie);
        ajouterContact(nouveau);
    }

    // ─────────────────────────────────────────────
    // MODIFIER un contact
    // ─────────────────────────────────────────────

    @Override
    public void modifierContact(int id) {
        Contact contact = contacts.get(id);
        if (contact == null) {
            System.out.println("❌ Aucun contact trouvé avec l'ID " + id);
            return;
        }

        System.out.println("\n── Modification du contact (laisser vide = inchangé) ──");
        contact.afficherDetails();

        // Modification du nom
        String nvNom = saisirChamp("Nouveau nom [" + contact.getNom() + "] : ");
        if (!nvNom.isEmpty()) {
            try { contact.setNom(nvNom); }
            catch (IllegalArgumentException e) { System.out.println("⚠️  " + e.getMessage()); }
        }

        // Modification du téléphone
        String nvTel = saisirChamp("Nouveau téléphone [" + contact.getTelephone() + "] : ");
        if (!nvTel.isEmpty()) {
            try { contact.setTelephone(nvTel); }
            catch (IllegalArgumentException e) { System.out.println("⚠️  " + e.getMessage()); }
        }

        // Modification de l'email
        String nvEmail = saisirChamp("Nouvel email [" + contact.getEmail() + "] : ");
        if (!nvEmail.isEmpty()) {
            try { contact.setEmail(nvEmail); }
            catch (IllegalArgumentException e) { System.out.println("⚠️  " + e.getMessage()); }
        }

        // Modification de la catégorie
        String nvCat = saisirChamp("Nouvelle catégorie [" + contact.getCategorie() + "] : ");
        if (!nvCat.isEmpty()) contact.setCategorie(nvCat);

        System.out.println("✅ Contact modifié avec succès.");
    }

    // ─────────────────────────────────────────────
    // SUPPRIMER un contact
    // ─────────────────────────────────────────────

    @Override
    public void supprimerContact(int id) {
        Contact contact = contacts.remove(id);
        if (contact != null) {
            System.out.println("✅ Contact '" + contact.getNom() + "' supprimé.");
        } else {
            System.out.println("❌ Aucun contact trouvé avec l'ID " + id);
        }
    }

    // ─────────────────────────────────────────────
    // RECHERCHER un contact
    // ─────────────────────────────────────────────

    @Override
    public void rechercherContact(String motCle) {
        String recherche = motCle.toLowerCase().trim();
        List<Contact> resultats = new ArrayList<>();

        for (Contact c : contacts.values()) {
            if (c.getNom().toLowerCase().contains(recherche)
                || c.getEmail().toLowerCase().contains(recherche)
                || c.getCategorie().toLowerCase().contains(recherche)) {
                resultats.add(c);
            }
        }

        if (resultats.isEmpty()) {
            System.out.println("🔍 Aucun contact trouvé pour : \"" + motCle + "\"");
        } else {
            System.out.println("\n🔍 " + resultats.size() + " résultat(s) pour \"" + motCle + "\" :");
            afficherEnTeteTableau();
            for (Contact c : resultats) {
                System.out.println(c);
            }
        }
    }

    // ─────────────────────────────────────────────
    // AFFICHER tous les contacts
    // ─────────────────────────────────────────────

    @Override
    public void afficherContacts() {
        if (contacts.isEmpty()) {
            System.out.println("📭 Aucun contact enregistré.");
            return;
        }

        System.out.println("\n📋 Liste de tous les contacts (" + contacts.size() + ") :");
        afficherEnTeteTableau();

        // Tri par nom avant affichage
        List<Contact> liste = new ArrayList<>(contacts.values());
        liste.sort(Comparator.comparing(Contact::getNom));
        for (Contact c : liste) {
            System.out.println(c);
        }
    }

    // ─────────────────────────────────────────────
    // EXPORT CSV
    // ─────────────────────────────────────────────

    @Override
    public void exporterCSV() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FICHIER_CSV))) {
            // En-tête CSV
            writer.println("id,nom,telephone,email,categorie");

            for (Contact c : contacts.values()) {
                // Échapper les virgules dans les valeurs avec des guillemets
                writer.printf("%d,\"%s\",\"%s\",\"%s\",\"%s\"%n",
                    c.getIdContact(),
                    c.getNom(),
                    c.getTelephone(),
                    c.getEmail(),
                    c.getCategorie()
                );
            }

            System.out.println("✅ " + contacts.size() + " contact(s) exporté(s) vers '" + FICHIER_CSV + "'");

        } catch (IOException e) {
            System.out.println("❌ Erreur lors de l'export CSV : " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // IMPORT CSV
    // ─────────────────────────────────────────────

    @Override
    public void importerCSV() {
        File fichier = new File(FICHIER_CSV);

        if (!fichier.exists()) {
            System.out.println("❌ Fichier '" + FICHIER_CSV + "' introuvable.");
            return;
        }

        int importes = 0;
        int erreurs  = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(fichier))) {
            String ligne;
            boolean premiereLigne = true;

            while ((ligne = reader.readLine()) != null) {
                // Ignorer l'en-tête
                if (premiereLigne) { premiereLigne = false; continue; }
                if (ligne.trim().isEmpty()) continue;

                try {
                    // Découper en tenant compte des guillemets
                    String[] champs = ligne.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                    if (champs.length < 5) throw new IllegalArgumentException("Ligne mal formée");

                    int    id        = Integer.parseInt(champs[0].trim());
                    String nom       = champs[1].trim().replace("\"", "");
                    String telephone = champs[2].trim().replace("\"", "");
                    String email     = champs[3].trim().replace("\"", "");
                    String categorie = champs[4].trim().replace("\"", "");

                    Contact c = new Contact(id, nom, telephone, email, categorie);
                    contacts.put(c.getIdContact(), c);
                    importes++;

                } catch (Exception e) {
                    System.out.println("⚠️  Ligne ignorée : " + ligne + " → " + e.getMessage());
                    erreurs++;
                }
            }

            System.out.printf("✅ Import terminé : %d contact(s) importé(s), %d erreur(s).%n", importes, erreurs);

        } catch (IOException e) {
            System.out.println("❌ Erreur de lecture du fichier CSV : " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // MENU PRINCIPAL
    // ─────────────────────────────────────────────

    /**
     * Affiche le menu interactif et gère les choix de l'utilisateur.
     */
    public void lancerMenu() {
        boolean continuer = true;

        while (continuer) {
            afficherMenu();
            int choix = lireEntier("Votre choix : ", 0, 8);

            switch (choix) {
                case 1 -> saisirEtAjouterContact();
                case 2 -> {
                    afficherContacts();
                    if (!contacts.isEmpty()) {
                        int id = lireEntier("ID du contact à modifier : ", 1, Integer.MAX_VALUE);
                        modifierContact(id);
                    }
                }
                case 3 -> {
                    afficherContacts();
                    if (!contacts.isEmpty()) {
                        int id = lireEntier("ID du contact à supprimer : ", 1, Integer.MAX_VALUE);
                        supprimerContact(id);
                    }
                }
                case 4 -> {
                    String motCle = saisirChamp("Mot-clé de recherche : ");
                    rechercherContact(motCle);
                }
                case 5 -> afficherContacts();
                case 6 -> importerCSV();
                case 7 -> exporterCSV();
                case 8 -> {
                    // Afficher les détails complets d'un contact
                    afficherContacts();
                    if (!contacts.isEmpty()) {
                        int id = lireEntier("ID du contact à afficher : ", 1, Integer.MAX_VALUE);
                        if (contacts.containsKey(id)) contacts.get(id).afficherDetails();
                        else System.out.println("❌ ID introuvable.");
                    }
                }
                case 0 -> {
                    System.out.println("\n👋 Au revoir ! Fermeture du Gestionnaire de Contacts.");
                    continuer = false;
                }
            }
            if (continuer && choix != 0) pauseConsole();
        }
        scanner.close();
    }

    // ─────────────────────────────────────────────
    // MÉTHODES UTILITAIRES PRIVÉES
    // ─────────────────────────────────────────────

    /** Affiche le menu principal de l'application */
    private void afficherMenu() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║     📒 GESTIONNAIRE DE CONTACTS v1.0     ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  1. ➕ Ajouter un contact                ║");
        System.out.println("║  2. ✏️  Modifier un contact               ║");
        System.out.println("║  3. 🗑️  Supprimer un contact              ║");
        System.out.println("║  4. 🔍 Rechercher un contact             ║");
        System.out.println("║  5. 📋 Afficher tous les contacts        ║");
       
        System.out.println("║  6. 👁️  Voir les détails d'un contact     ║");
        System.out.println("║  0. ❌ Quitter                           ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    /** En-tête du tableau d'affichage */
    private void afficherEnTeteTableau() {
        System.out.println("─".repeat(75));
        System.out.printf("[%-3s] %-20s | %-15s | %-10s | %s%n",
            "ID", "NOM", "TÉLÉPHONE", "CATÉGORIE", "EMAIL");
        System.out.println("─".repeat(75));
    }

    /** Lit une saisie texte non nulle */
    private String saisirChamp(String invite) {
        System.out.print(invite);
        return scanner.nextLine().trim();
    }

    /** Lit un entier dans un intervalle donné avec gestion d'erreur */
    private int lireEntier(String invite, int min, int max) {
        while (true) {
            try {
                System.out.print(invite);
                int valeur = Integer.parseInt(scanner.nextLine().trim());
                if (valeur >= min && valeur <= max) return valeur;
                System.out.println("⚠️  Saisir un nombre entre " + min + " et " + max);
            } catch (NumberFormatException e) {
                System.out.println("⚠️  Saisir un nombre entier valide.");
            }
        }
    }

    /** Pause — attend que l'utilisateur appuie sur Entrée */
    private void pauseConsole() {
        System.out.print("\n[Appuyez sur Entrée pour continuer...]");
        scanner.nextLine();
    }
}
