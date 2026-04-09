import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        String hlavicka = "";
        Path soubor = Path.of("data", "kontakty.csv");

        try {
            // Otevření BufferedWriter v try-with-resources
            try (BufferedReader reader = Files.newBufferedReader(soubor))
            {
                hlavicka = reader.readLine();
                String radek;

                var db = DocumentBuilderFactory.newInstance();
                var builder = db.newDocumentBuilder();
                Document doc = builder.newDocument();

                Element root = doc.createElement("studenti");
                doc.appendChild(root);

                while ((radek = reader.readLine()) != null) {
                    String[] cols = radek.split(",");

                    Element student = doc.createElement("student");

                    Element jmeno = doc.createElement("jmeno");
                    jmeno.appendChild(doc.createTextNode(cols[0]));

                    Element prijmeni = doc.createElement("prijmeni");
                    prijmeni.appendChild(doc.createTextNode(cols[1]));

                    Element email = doc.createElement("email");
                    email.appendChild(doc.createTextNode(cols[2]));

                    Element telefon = doc.createElement("telefon");
                    telefon.appendChild(doc.createTextNode(cols[3]));

                    student.appendChild(jmeno);
                    student.appendChild(prijmeni);
                    student.appendChild(email);
                    student.appendChild(telefon);
                    root.appendChild(student);
                }

                Transformer transformer = TransformerFactory.newInstance().newTransformer();
                transformer.setOutputProperty(OutputKeys.INDENT, "yes");
                transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
                transformer.transform(new DOMSource(doc), new StreamResult("vystup.xml"));

            } catch (TransformerConfigurationException e) {
                throw new RuntimeException(e);
            } catch (TransformerException e) {
                throw new RuntimeException(e);
            } catch (ParserConfigurationException e) {
                throw new RuntimeException(e);
            }
        } catch (IOException e) {
            System.out.println("Chyba při čtení souboru:");
            e.printStackTrace();
        }
    }
}