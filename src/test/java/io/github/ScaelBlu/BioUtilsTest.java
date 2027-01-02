package io.github.ScaelBlu;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(InputFileResolver.class)
class BioUtilsTest {

    //Exercise 1: Counting DNA Nucleotides
    @Test
    void testCountDnaNucleotides(@InputFile("/01-nucleotide-counting.txt") BufferedReader dna) {
        assertEquals("198 220 196 212", BioUtils.countDnaNucleotides(dna));
    }

    //Exercise 2: Transcribing DNA into RNA
    @Test
    void testTranscribeDnaToRna(@InputFile("/02-transcribe-dna-to-rna.txt") BufferedReader dna,
                                @InputFile("/02-expected.txt") String rna) {
        assertEquals(rna, BioUtils.transcribeDnaToRna(dna));
    }

    //Exercise 3: Complementing a Strand of DNA
    @Test
    void testReverseComplementingDna(@InputFile("/03-reverse-complementing-dna.txt") BufferedReader dna,
                                     @InputFile("/03-expected.txt") String complementer) {
        assertEquals(complementer, BioUtils.reverseComplementerOf(dna));
    }

    //Exercise 4: Rabbits and Recurrence Relations
    @ParameterizedTest(name = "Expects {2} population with {1} reproduction rate after {0} month(s)")
    @CsvFileSource(
            resources = "/04-recurrent-population-growth.txt",
            delimiterString = " "
    )
    void testCalculatingPopulationAfterMonths(int months, int reproductionRate, long expected) {
        assertEquals(expected, BioUtils.calculatePopulationAfterMonths(months, reproductionRate));
    }

    //Exercise 5: Computing GC Content
    @Test
    void testGCCountCalculation(@InputFile("/05-expected.txt") String expectedOutput,
                                @InputFile("/05-rosalind-sample1.fasta") BufferedReader input) throws IOException {
        assertEquals(expectedOutput, BioUtils.findHighestGcContent((input)));
    }

    //Exercise 6: Counting Point Mutations
    @Test
    void testPointMutationCounter(@InputFile("/06-sequences-to-compare.txt") BufferedReader strands) throws IOException {
        assertEquals(470, BioUtils.countPointMutations(strands));
    }

    //Exercise 7: Mendel's First Law
    @ParameterizedTest
    @CsvSource({
            "2, 2, 2, 0.78333",
            "19, 21, 26, 0.69674"
    })
    void testCalculateDominantPhenotypeProbability(int AA, int Aa, int aa, BigDecimal expected) {
        assertEquals(expected, BioUtils.calculateDominantPhenotypeProbability(AA, Aa, aa, 5));
    }

    //Exercise 8: Translating RNA into Protein
    @Test
    void testRnaTranslation(@InputFile("/08-mRNA-to-translate.txt") BufferedReader mRNA,
                            @InputFile("/08-protein-sequence.txt") String expected) {
        assertEquals(expected, BioUtils.mRnaTranslator(
                mRNA,
                OpenReadingFrame.FIRST,
                GeneticCodeType.UNIVERSAL,
                false
        ));
    }

    //Exercise 9: Finding a Motif in DNA
    @Test
    void testMotifFinder(@InputFile("/09-sequence-and-motif-to-find.txt") BufferedReader input) throws IOException {
        assertEquals(List.of(31, 60, 131, 179, 300, 317, 338, 345, 352, 359, 409, 527, 631, 649, 656, 741,
                        748, 806, 836, 843, 859, 880),
                BioUtils.findAllMotifs(input));
        assertEquals(List.of(2, 4, 10), BioUtils.findAllMotifs("GATATATGCATATACTT", "ATAT"));
    }

    //Exercise 10: Consensus and Profile
    @Test
    void testCreateConsensusSequence(@InputFile("/10-fasta-sequences.fasta") BufferedReader input,
                                     @InputFile("/10-expected-output.txt") String expected) throws IOException {
        assertEquals(expected, BioUtils.createConsensusSequence(input));
    }

    //Exercise 11: Mortal Fibonacci Rabbit
    @ParameterizedTest(name = "Expects {2} population with {1} lifespan after {0} month(s)")
    @CsvFileSource(
            resources = "/11-mortal-fibonacci-rabbit.txt",
            delimiterString = " "
    )
    void testCalculateMortalFibonacciPopulation(int months, int lifespan, BigInteger expected) {
        assertEquals(expected, BioUtils.calculateMortalFibonacciPopulation(months, lifespan));
    }

    //Exercise 12: Overlap Graphs
    @Test
    void testFindOverlappingSequences(@InputFile("/12-expected.txt") String expectedOutput,
              @InputFile("/12-dna-strings-collection.fasta") BufferedReader input) throws IOException {
        assertEquals(expectedOutput, BioUtils.findOverlappingSequences(input, 3));
    }

    //Exercise 13: Calculating Expected Offspring
    @Test
    void testCalculateExpectedDominantOffspring() {
        assertEquals(147733.5, BioUtils.calculateExpectedDominantOffspring(
                new int[]{18564, 16118, 16881, 18835, 16355, 17182}
        ));
    }

    //Exercise 14: Finding a Shared Motif
    @Test
    void testFindSharedMotif(@InputFile("/test.fasta") BufferedReader fasta,
                             @InputFile("/14-expected.txt") String expected) throws IOException {
        assertEquals(expected, BioUtils.findFirstSharedMotif(fasta));
    }

    //Exercise 15: Independent Alleles
    @ParameterizedTest(
            name ="Expects {2} probability of at least {1} double heterozygote descendant after {0} generation")
    @CsvFileSource(
            resources = "/15-independent-alleles.txt",
            delimiterString = " "
    )
    void testCalculateDoubleHeterozygoteProbability(int generation, int atLeast, double expected) {
        assertEquals(
                expected,
                BioUtils.calculateDoubleHeterozygoteProbability(generation, atLeast).doubleValue(),
                0.00000000001
        );
    }

    //Exercise 16: Finding a Protein Motif
    @Test
    void testFindGlycosylationMotifs(@InputFile("/16-expected.txt") String expected,
                                     @InputFile("/16-uniprot-protein-identifiers.txt") BufferedReader reader)
            throws IOException, InterruptedException {
        final String[] IDs = reader.lines().toArray(String[]::new);
        assertEquals(expected, BioUtils.findGlycosylationMotifs(IDs));

    }
}