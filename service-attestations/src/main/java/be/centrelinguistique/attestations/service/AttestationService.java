package be.centrelinguistique.attestations.service;

import be.centrelinguistique.attestations.client.*;
import be.centrelinguistique.attestations.dto.*;
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service @RequiredArgsConstructor @Slf4j
public class AttestationService {

    private final PresencesClient presencesClient;
    private final UtilisateursClient utilisateursClient;

    @Value("${pdf.output-dir:/tmp/attestations}")
    private String outputDir;

    private static final DateTimeFormatter FR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] genererAttestation(AttestationRequest req) throws IOException {
        // 1. Charger les données
        UtilisateurDto user = utilisateursClient.findById(req.utilisateurId());
        List<PresenceDto> presences = presencesClient.parPeriode(
                req.utilisateurId(), req.periodDebut(), req.periodeFin());

        // 2. Générer le PDF avec iText7
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document doc = new Document(pdf);

        // En-tête
        doc.add(new Paragraph("CENTRE LINGUISTIQUE DE BRUXELLES")
            .setFontSize(18).setBold().setTextAlignment(TextAlignment.CENTER));
        doc.add(new Paragraph("Attestation de Présence")
            .setFontSize(14).setTextAlignment(TextAlignment.CENTER).setMarginBottom(20));

        // Informations apprenant
        doc.add(new Paragraph("Informations de l'apprenant").setBold().setFontSize(12));
        doc.add(new Paragraph(String.format("Nom : %s %s", user.prenom(), user.nom())));
        doc.add(new Paragraph(String.format("Email : %s", user.email())));
        doc.add(new Paragraph(String.format("Période : du %s au %s",
            req.periodDebut().format(FR), req.periodeFin().format(FR))));
        doc.add(new Paragraph(String.format("Nombre de présences enregistrées : %d",
            presences.size())).setMarginBottom(15));

        // Tableau des présences
        if (!presences.isEmpty()) {
            doc.add(new Paragraph("Détail des présences").setBold().setFontSize(12));
            Table table = new Table(new float[]{3, 2}).useAllAvailableWidth();
            table.addHeaderCell(new Cell().add(new Paragraph("Date").setBold()));
            table.addHeaderCell(new Cell().add(new Paragraph("Mode").setBold()));

            presences.forEach(p -> {
                table.addCell(p.pointeA().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
                table.addCell(p.methode());
            });
            doc.add(table);
        }

        // Pied de page
        doc.add(new Paragraph(String.format(
            "\nFait à Bruxelles, le %s", LocalDate.now().format(FR)))
            .setMarginTop(30));
        doc.add(new Paragraph("Signature et cachet de l'établissement").setItalic());

        doc.close();

        // Sauvegarder sur disque
        Files.createDirectories(Paths.get(outputDir));
        String filename = String.format("attestation_%s_%s.pdf", req.utilisateurId(), UUID.randomUUID());
        Files.write(Paths.get(outputDir, filename), baos.toByteArray());
        log.info("Attestation générée : {}", filename);

        return baos.toByteArray();
    }
}
