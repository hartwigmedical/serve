package com.hartwig.serve.sources.ckb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.List;

import com.hartwig.serve.ckb.classification.CkbClassificationConfig;
import com.hartwig.serve.ckb.datamodel.CkbEntry;
import com.hartwig.serve.ckb.datamodel.clinicaltrial.ImmutableVariantRequirementDetail;
import com.hartwig.serve.ckb.datamodel.variant.Variant;
import com.hartwig.serve.common.classification.EventType;
import com.hartwig.serve.datamodel.MutationType;
import com.hartwig.serve.datamodel.fusion.ActionableFusion;
import com.hartwig.serve.datamodel.range.RangeTestFactory;
import com.hartwig.serve.extraction.EventExtractorOutput;
import com.hartwig.serve.extraction.ExtractionResult;
import com.hartwig.serve.extraction.ImmutableEventExtractorOutput;
import com.hartwig.serve.extraction.codon.CodonAnnotation;
import com.hartwig.serve.extraction.codon.ImmutableCodonAnnotation;
import com.hartwig.serve.extraction.events.EventInterpretation;
import com.hartwig.serve.refgenome.RefGenomeResourceTestFactory;
import com.hartwig.serve.sources.ckb.blacklist.CkbBlacklistTestFactory;
import com.hartwig.serve.sources.ckb.treatmentapproach.TreatmentApproachTestFactory;

import org.apache.commons.compress.utils.Lists;
import org.jetbrains.annotations.NotNull;
import org.junit.Test;

public class CkbExtractorTest {

    @Test
    public void canExtractEvidenceFromCkbEntries() {
        CkbExtractor evidenceExtractor = CkbExtractorFactory.createEvidenceExtractor(CkbClassificationConfig.build(),
                RefGenomeResourceTestFactory.buildTestResource37(),
                TreatmentApproachTestFactory.createEmptyCurator(),
                CkbBlacklistTestFactory.createEmptyEvidenceBlacklist());

        ExtractionResult evidenceResult = evidenceExtractor.extract(createCkbEntryTestDatabase());
        assertEquals(1, evidenceResult.knownHotspots().size());
        assertEquals(3, evidenceResult.knownGenes().size());
        assertEquals(1, evidenceResult.knownCopyNumbers().size());
        assertEquals(1, evidenceResult.knownFusions().size());
        assertEquals(1, evidenceResult.actionableHotspots().size());
        assertEquals(1, evidenceResult.actionableCodons().size());
        assertEquals(1, evidenceResult.actionableExons().size());
        assertEquals(2, evidenceResult.actionableGenes().size());
        assertEquals(1, evidenceResult.actionableFusions().size());
        assertEquals(1, evidenceResult.actionableCharacteristics().size());
    }

    @Test
    public void canExtractTrialsFromCkbEntries() {
        CkbExtractor trialExtractor = CkbExtractorFactory.createTrialExtractor(CkbClassificationConfig.build(),
                RefGenomeResourceTestFactory.buildTestResource37(),
                CkbBlacklistTestFactory.createEmptyStudyBlacklist());

        ExtractionResult trialResult = trialExtractor.extract(createCkbEntryTestDatabase());
        assertEquals(0, trialResult.knownHotspots().size());
        assertEquals(0, trialResult.knownGenes().size());
        assertEquals(0, trialResult.knownCopyNumbers().size());
        assertEquals(0, trialResult.knownFusions().size());
        assertEquals(1, trialResult.actionableHotspots().size());
        assertEquals(1, trialResult.actionableCodons().size());
        assertEquals(1, trialResult.actionableExons().size());
        assertEquals(2, trialResult.actionableGenes().size());
        assertEquals(1, trialResult.actionableFusions().size());
        assertEquals(1, trialResult.actionableCharacteristics().size());
    }

    @Test
    public void canCurateCodons() {
        EventExtractorOutput extractorOutput = ImmutableEventExtractorOutput.builder()
                .codons(List.of(
                        ImmutableCodonAnnotation.builder()
                                .from(RangeTestFactory.createTestRangeAnnotation())
                                .gene("BRAF")
                                .chromosome("1")
                                .start(140753335)
                                .end(140753337)
                                .applicableMutationType(MutationType.ANY)
                                .inputTranscript("A")
                                .inputCodonRank(600)
                                .build(),
                        ImmutableCodonAnnotation.builder()
                                .from(RangeTestFactory.createTestRangeAnnotation())
                                .gene("KRAS")
                                .chromosome("1")
                                .start(10)
                                .end(20)
                                .applicableMutationType(MutationType.ANY)
                                .inputTranscript("transcript")
                                .inputCodonRank(600)
                                .build()
                ))
                .build();

        List<CodonAnnotation> curatedCodons = CkbExtractor.curateCodons(extractorOutput).codons();

        assertNotNull(curatedCodons);
        
        CodonAnnotation codon1 = findByGene(curatedCodons, "BRAF");
        assertEquals(140753335, codon1.start());
        assertEquals(140753337, codon1.end());
        assertEquals("ENST00000646891", codon1.inputTranscript());

        CodonAnnotation codon2 = findByGene(curatedCodons, "KRAS");
        assertEquals("KRAS", codon2.gene());
        assertEquals(10, codon2.start());
        assertEquals(20, codon2.end());
        assertEquals("transcript", codon2.inputTranscript());
    }

    @NotNull
    private static CodonAnnotation findByGene(@NotNull Iterable<CodonAnnotation> codons, @NotNull String geneToFind) {
        for (CodonAnnotation codon : codons) {
            if (codon.gene().equals(geneToFind)) {
                return codon;
            }
        }

        throw new IllegalStateException("Could not find gene " + geneToFind);
    }

    @NotNull
    private static List<CkbEntry> createCkbEntryTestDatabase() {
        List<CkbEntry> ckbEntries = Lists.newArrayList();
        ckbEntries.add(createWithOpenMolecularTrial("KIT", "amp", "KIT amp", "sensitive", "Actionable"));
        ckbEntries.add(createWithOpenMolecularTrial("BRAF", "V600E", "BRAF V600E", "sensitive", "Actionable"));
        ckbEntries.add(createWithOpenMolecularTrial("NTRK3", "fusion promiscuous", "NTRK3 fusion promiscuous", "sensitive", "Actionable"));
        ckbEntries.add(createWithOpenMolecularTrial("BRAF", "V600", "BRAF V600", "sensitive", "Actionable"));
        ckbEntries.add(createWithOpenMolecularTrial("BRAF", "exon 1 deletion", "BRAF exon 1 deletion", "sensitive", "Actionable"));
        ckbEntries.add(createWithOpenMolecularTrial("-", "MSI high", "MSI high", "sensitive", "Actionable"));
        ckbEntries.add(createWithOpenMolecularTrial("ALK", "EML4-ALK", "EML4-ALK Fusion", "sensitive", "Actionable"));

        return ckbEntries;
    }

    @NotNull
    private static CkbEntry createWithOpenMolecularTrial(@NotNull String gene, @NotNull String variant, @NotNull String fullName,
            @NotNull String responseType, @NotNull String evidenceType) {
        CkbEntry baseEntry = CkbTestFactory.createEntry(gene,
                variant,
                fullName,
                responseType,
                evidenceType,
                "any treatment",
                "any indication",
                "A",
                "DOID:162");

        return CkbTestFactory.builder()
                .from(baseEntry)
                .clinicalTrials(List.of(CkbTestFactory.createTrialWithTherapy("Recruiting",
                        List.of(ImmutableVariantRequirementDetail.builder()
                                .profileId(baseEntry.profileId())
                                .requirementType("required")
                                .build()),
                        List.of(CkbTestFactory.createLocation("Netherlands", null)),
                        "nctid",
                        "title",
                        List.of(CkbTestFactory.createTherapy("Nivolumab")),
                        List.of(CkbTestFactory.createIndication("test", "JAX:10000006")),
                        List.of("senior", "child", "adult"))))
                .build();
    }

    @Test
    public void shouldNotRepeatGeneInSourceEventForFusionsWithColonSeparator() {
        ExtractionResult result = extractFusion("EML4 exon6::ALK exon20");

        // The sourceEvent on the actionable event is what ends up in serve.json.
        assertEquals("EML4 exon 6::ALK exon 20", onlyActionableFusion(result).sourceEvent());

        assertEquals(1, result.knownFusions().size());
        assertEquals(1, result.eventInterpretations().size());

        EventInterpretation interpretation = result.eventInterpretations().iterator().next();
        assertEquals("EML4 exon 6::ALK exon 20", interpretation.sourceEvent());
        assertEquals("EML4", interpretation.interpretedGene());
        assertEquals("EML4 exon 6::ALK exon 20", interpretation.interpretedEvent());
        assertEquals(EventType.FUSION_PAIR, interpretation.interpretedEventType());
    }

    @Test
    public void shouldKeepGenePrefixInSourceEventForFusionsWithDashSeparator() {
        // The gene is repeated here too, but that is pre-existing behaviour for the "-" notation and deliberately left alone.
        ExtractionResult result = extractFusion("EML4-ALK");

        assertEquals("EML4 EML4-ALK", onlyActionableFusion(result).sourceEvent());
        assertEquals("EML4 EML4-ALK", result.eventInterpretations().iterator().next().sourceEvent());
    }

    @NotNull
    private static ExtractionResult extractFusion(@NotNull String variant) {
        Variant fusionVariant = CkbTestFactory.createVariant("EML4", variant, variant);

        return ckbExtractor().extract(List.of(createCkbEntry(List.of(fusionVariant),
                "sensitive",
                "Actionable",
                "any treatment",
                "any indication",
                "A",
                "Guideline",
                "DOID:162")));
    }

    @NotNull
    private static CkbEntry createCkbEntry(@NotNull List<Variant> variants, @NotNull String responseType,
            @NotNull String evidenceType, @NotNull String therapyName, @NotNull String indicationName,
            @NotNull String level, @NotNull String approvalStatus, @NotNull String termId) {
        return CkbTestFactory.builder()
                .variants(variants)
                .addEvidences(CkbTestFactory.createEvidence(responseType, evidenceType, therapyName, indicationName, level, approvalStatus,
                        termId))
                .build();
    }

    @NotNull
    private static ActionableFusion onlyActionableFusion(@NotNull ExtractionResult result) {
        assertEquals(1, result.actionableFusions().size());
        return result.actionableFusions().iterator().next();
    }

    @NotNull
    private static CkbExtractor ckbExtractor() {
        return CkbExtractorFactory.createEvidenceExtractor(CkbClassificationConfig.build(),
                RefGenomeResourceTestFactory.buildTestResource37(),
                TreatmentApproachTestFactory.createEmptyCurator(),
                CkbBlacklistTestFactory.createEmptyEvidenceBlacklist());
    }
}