package org.example;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.*;
import javax.xml.xpath.*;
import java.io.InputStream;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        String xmlResource = "/cinema.xml";
        String xsdResource = "/cinema.xsd";

        try (InputStream xmlStream = Main.class.getResourceAsStream(xmlResource);
             InputStream xsdStream = Main.class.getResourceAsStream(xsdResource)) {

            if (xmlStream == null) {
                System.err.println("Impossible de trouver " + xmlResource + " dans resources.");
                return;
            }
            if (xsdStream == null) {
                System.err.println("Impossible de trouver " + xsdResource + " dans resources.");
                return;
            }

            // 1) Validation XML <-> XSD
            boolean valid = validateXMLSchema(xsdStream, xmlStream);
            // après validation, si on veut réutiliser le xmlStream on doit rouvrir, donc on le ferme et on rouvrira pour parsing
            System.out.println("Validation XSD : " + (valid ? "OK" : "ÉCHEC"));

            if (!valid) {
                System.err.println("Arrêt : le document XML n'est pas conforme au XSD.");
                return;
            }

            // 2) Parse XML en DOM pour XPath
            try (InputStream xmlStream2 = Main.class.getResourceAsStream(xmlResource)) {
                if (xmlStream2 == null) {
                    System.err.println("Impossible de relire " + xmlResource);
                    return;
                }

                DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                dbf.setNamespaceAware(false); // notre example n'utilise pas d'espace de noms complexes
                DocumentBuilder db = dbf.newDocumentBuilder();
                Document doc = db.parse(xmlStream2);

                // Préparer XPath
                XPathFactory xPathFactory = XPathFactory.newInstance();
                XPath xpath = xPathFactory.newXPath();

                // Exemple 1 : tous les titres
                System.out.println("\n1) Tous les titres de films :");
                NodeList titres = (NodeList) xpath.evaluate("/cinema/film/titre",
                        doc, XPathConstants.NODESET);
                for (int i = 0; i < titres.getLength(); i++) {
                    System.out.println(" - " + titres.item(i).getTextContent());
                }

                // Exemple 2 : films réalisés par "Rim Mohamed"
                System.out.println("\n2) Films réalisés par 'Rim Mohamed' :");
                String expr2 = "/cinema/film[realisateur='Rim Mohamed']/titre";
                NodeList filmsParRim = (NodeList) xpath.evaluate(expr2, doc, XPathConstants.NODESET);
                for (int i = 0; i < filmsParRim.getLength(); i++) {
                    System.out.println(" - " + filmsParRim.item(i).getTextContent());
                }

                // Exemple 3 : titres des films sortis après 2022
                System.out.println("\n3) Titres des films après 2022 :");
                String expr3 = "/cinema/film[number(annee) > 2022]/titre";
                NodeList recent = (NodeList) xpath.evaluate(expr3, doc, XPathConstants.NODESET);
                for (int i = 0; i < recent.getLength(); i++) {
                    System.out.println(" - " + recent.item(i).getTextContent());
                }

                // Exemple 4 : lister les acteurs du film avec id='f1'
                System.out.println("\n4) Acteurs du film id='f1' :");
                String expr4 = "/cinema/film[@id='f1']/acteurs/acteur";
                NodeList acteurs = (NodeList) xpath.evaluate(expr4, doc, XPathConstants.NODESET);
                for (int i = 0; i < acteurs.getLength(); i++) {
                    System.out.println(" - " + acteurs.item(i).getTextContent());
                }

                // Exemple 5 : compter le nombre de films
                String expr5 = "count(/cinema/film)";
                Double count = (Double) xpath.evaluate(expr5, doc, XPathConstants.NUMBER);
                System.out.println("\n5) Nombre total de films : " + count.intValue());

            }

        } catch (Exception e) {
            System.err.println("Erreur inattendue : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static boolean validateXMLSchema(InputStream xsdStream, InputStream xmlStream) {
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            StreamSource xsdSource = new StreamSource(xsdStream);
            Schema schema = factory.newSchema(xsdSource);
            Validator validator = schema.newValidator();
            StreamSource xmlSource = new StreamSource(xmlStream);
            validator.validate(xmlSource);
            return true;
        } catch (SAXException e) {
            System.err.println("Erreur de validation XSD : " + e.getMessage());
            return false;
        } catch (IOException e) {
            System.err.println("IO exception durant validation : " + e.getMessage());
            return false;
        }
    }
}
