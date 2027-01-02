package io.github.ScaelBlu;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class BioUtils {

    public static final Set<Character> RIBONUCLEOTIDES = Set.of('U', 'A', 'G', 'C');

    public static final Set<Character> D_RIBONUCLEOTIDES = Set.of('T', 'A', 'G', 'C');

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final static String UNIPROT_URL_TEMPLATE = "https://rest.uniprot.org/uniprotkb/%s.fasta";

//Exercise 1: Counting DNA Nucleotides
    /**
     * Counts each nucleotide in the given DNA.
     * @param dna a DNA string reader.
     * @return a string with the count of A, C, G, and T respectively.
     */
    public static String countDnaNucleotides(BufferedReader dna) {
        final Map<Character, Long> nucleotides = dna.lines()
                .flatMap(line -> line.strip().toUpperCase().chars()
                        .filter(n -> {
                            if (!D_RIBONUCLEOTIDES.contains((char) n)) {
                                throw new IllegalArgumentException("Invalid nucleotide: ".concat(String.valueOf((char) n)));
                            }
                            return true;
                        })
                        .mapToObj(i -> (char) i))
                .collect(Collectors.groupingBy(c -> c, Collectors.counting()));

        return String.join(" ",
                nucleotides.get('A').toString(),
                nucleotides.get('C').toString(),
                nucleotides.get('G').toString(),
                nucleotides.get('T').toString());
    }

//Exercise 2: Transcribing DNA into RNA
    /**
     * Transcribes the given DNA sense strand into RNA (not a real transcription!).
     * @param dna a DNA string reader.
     * @return a transcribed RNA (changed T -> U).
     */
    public static String transcribeDnaToRna(BufferedReader dna) {
        return dna.lines()
                .map(line -> line.strip().toUpperCase().replace('T', 'U'))
                .collect(Collectors.joining());
    }

//Exercise 3: Complementing a Strand of DNA
    /**
     * Generates the reverse complementer of the given DNA strand.
     * @param dna a DNA string reader.
     * @return the reverse complementer DNA strand.
     */
    public static String reverseComplementerOf(BufferedReader dna) {
        return dna.lines()
                .flatMap(line -> line.strip().toUpperCase().chars()
                        .mapToObj(c -> (char) c))
                .map(n ->
                            switch (n) {
                                case 'A' -> 'T';
                                case 'C' -> 'G';
                                case 'G' -> 'C';
                                case 'T' -> 'A';
                                default ->
                                        throw new IllegalArgumentException("Invalid nucleotide: ".concat(String.valueOf(n)));
                })
                .collect(Collector.of(
                        StringBuilder::new,
                        StringBuilder::append,
                        StringBuilder::append,
                        StringBuilder::reverse
                ))
                .toString();
    }

//Exercise 4: Rabbits and Recurrence Relations
    /**
     * Calculates the population in pairs. The individuals are immortal and each pair becomes sexually mature after one
     * month. Every mature pair produces male and female offspring according to the reproduction rate. The population starts
     * with one immature pair.
     * @param months the growing period in months.
     * @param reproductionRate the produced immature offspring pairs.
     * @return the size of the population after the given months.
     */
    public static long calculatePopulationAfterMonths(int months, int reproductionRate) {
        long initialPopulation = 1;
        long mature = 0;
        for(int i = 1; i < months; i++) {
            final long previouslyMature = mature;
            mature = initialPopulation;
            initialPopulation += previouslyMature * reproductionRate;
        }
        return initialPopulation;
    }

//Exercise 5: Computing GC Content
    /**
     * Finds the highest GC content among the sequences of the given FASTA file.
     * @param fasta the reader of the FASTA file
     * @return the highest GC percentage with its label
     * @throws IOException if an I/O error occurs.
     */
    public static String findHighestGcContent(BufferedReader fasta) throws IOException {
        String line;
        String currentLabel = null;
        StringBuilder currentSequence = new StringBuilder();
        GcContent highest = new GcContent(null, BigDecimal.ZERO);
        while ((line = fasta.readLine()) != null) {
            if (line.startsWith(">")) {
                if (currentLabel != null) {
                    highest = compareGcContent(currentLabel, currentSequence, highest);
                }
                currentLabel = line.substring(1);
                currentSequence = new StringBuilder(line);
            } else {
                currentSequence.append(line.toUpperCase().strip());
            }
        }
        highest = compareGcContent(currentLabel, currentSequence, highest);
        return String.format("%s%n%s", highest.label(), highest.percentage());
    }

    /**
     * A container record for the sequence label and its GC percentage.
     * @param label the label of the sequence.
     * @param percentage the percentage of the sequence.
     */
    private record GcContent(String label, BigDecimal percentage) {}

    /**
     * Calculates the GC content of the current sequence and compares it to the highest.
     * @param currentLabel the label of the current sequence.
     * @param currentSequence the sequence being processed.
     * @param highest the record holding the highest GC content found so far.
     * @return the record with higher GC content.
     */
    private static GcContent compareGcContent(String currentLabel, StringBuilder currentSequence, GcContent highest) {
        final BigDecimal nucleotideCount = new BigDecimal(currentSequence.length());
        final long gcCount = currentSequence.chars()
                .filter(nucleotide -> nucleotide == 'G' || nucleotide == 'C')
                .count();
        final BigDecimal currentGcContent = new BigDecimal(gcCount)
                .multiply(new BigDecimal(100))
                .divide(nucleotideCount, 6, RoundingMode.HALF_UP);
        if (currentGcContent.compareTo(highest.percentage()) > 0) {
            return new GcContent(currentLabel, currentGcContent);
        }
        return highest;
    }

//Exercise 6: Counting Point Mutations
    /**
     * Counts the Hamming distance (the number of point mutations) between two DNA strands.
     * @param strands reader of the two DNA strands to compare.
     * @return the number of point mutations.
     * @throws IOException if an I/O error occurs.
     */
    public static long countPointMutations(BufferedReader strands) throws IOException {
        long hammingDistance = 0;
        final char[] firstStrand = strands.readLine().strip().toUpperCase().toCharArray();
        final char[] secondStrand = strands.readLine().strip().toUpperCase().toCharArray();
        if (firstStrand.length != secondStrand.length) {
            throw new IllegalArgumentException("Lengths must be equal.");
        }
        for (int i = 0; i < firstStrand.length; i++) {
            if (!D_RIBONUCLEOTIDES.contains(firstStrand[i]) || !D_RIBONUCLEOTIDES.contains(secondStrand[i])) {
                throw new IllegalArgumentException("Invalid nucleotide at pos: %d".formatted(i));
            }
            if (firstStrand[i] != secondStrand[i]) {
                hammingDistance++;
            }
        }
        return hammingDistance;
    }

//Exercise 7: Mendel's First Law
    /**
     * Calculates the probability of offspring having a dominant phenotype in a conceptual population where the numbers
     * of homozygous dominant, heterozygous, and homozygous recessive individuals are given. Every individual is able to
     * mate with any other. The phenotype is determined by a single gene and follows mendelian inheritance.
     * @param homoDominants the number of homozygous dominant individuals.
     * @param heterozygous the number of heterozygous individuals.
     * @param homoRecessives the number of homozygous recessive individuals.
     * @param scale the scale of the result (number of decimal places).
     * @return the probability of an offspring having a dominant phenotype.
     */
    public static BigDecimal calculateDominantPhenotypeProbability(long homoDominants, long heterozygous, long homoRecessives, int scale) {
        if (homoDominants < 0 || heterozygous < 0 || homoRecessives < 0 || scale < 0) {
            throw new IllegalArgumentException("Arguments must be non-negative integers!");
        }

        final long totalIndividuals = homoDominants + heterozygous + homoRecessives;
        if (totalIndividuals < 2) {
            return BigDecimal.ZERO;
        }

        final BigDecimal totalPairs =  new BigDecimal(MathUtils.combination(totalIndividuals, 2));

        final BigDecimal hetHetPairs = new BigDecimal(MathUtils.combination(heterozygous, 2));
        final BigDecimal recessivesFromHetHet = hetHetPairs.multiply(new BigDecimal("0.25"));

        final BigDecimal recHetPairs = BigDecimal.valueOf(homoRecessives).multiply(BigDecimal.valueOf(heterozygous));
        final BigDecimal recessivesFromRecHet = recHetPairs.multiply(new BigDecimal("0.5"));

        final BigDecimal recRecPairs = new BigDecimal(MathUtils.combination(homoRecessives, 2));

        final BigDecimal totalRecessiveOffspring = recessivesFromHetHet
                .add(recessivesFromRecHet)
                .add(recRecPairs);
        final BigDecimal totalDominantOffspring = totalPairs
                .subtract(totalRecessiveOffspring);

        return totalDominantOffspring.divide(totalPairs, scale, RoundingMode.HALF_UP);
    }

//Exercise 8: Translating RNA into Protein
    /**
     * Translates an mRNA sequence into protein sequence.
     * @param mRna mRna string to translate.
     * @param frame the reading frame of translation. Determines the offset of the codon triplets.
     * @param codeType determines the rules of codon-amino acid assignment.
     * @param terminateAtStop translation stops at stop codons if true.
     * @return a translated protein string.
     */
    public static String mRnaTranslator(BufferedReader mRna, OpenReadingFrame frame,
                                        GeneticCodeType codeType, boolean terminateAtStop) {
        final Map<String, TranslationUnit> codonTable = getCodonTable(codeType);
        final StringBuffer codonBuilder = new StringBuffer();
        return mRna.lines()
                .flatMapToInt(line -> line.strip().toUpperCase().chars())
                .filter(n -> {
                    if (!RIBONUCLEOTIDES.contains((char) n)) {
                        throw new IllegalArgumentException("Invalid nucleotide: %s.".formatted((char) n));
                    }
                    return true;
                })
                .skip(frame.getOffset())
                .mapToObj(n -> {
                    if (codonBuilder.length() < 3) {
                        codonBuilder.append((char) n);
                        return "";
                    }
                    final String codon = codonBuilder.toString();
                    codonBuilder.setLength(0);
                    codonBuilder.append((char) n);
                    return codon;
                })
                .filter(s -> !s.isEmpty())
                .map(codon -> codonTable.get(codon).getSymbol())
                .takeWhile(symbol -> !terminateAtStop || symbol.equals("*"))
                .collect(Collectors.joining());
    }

    /**
     * Generates the codon table for codon-amino acid translation.
     * @param codeType the type of the genetic code for the assignment rules.
     * @return a Map of the 64 possible codon.
     */
    public static Map<String, TranslationUnit> getCodonTable(GeneticCodeType codeType) {
        final Map<String, TranslationUnit> codonTable = new HashMap<>();
        for (char n1 : RIBONUCLEOTIDES) {
            for (char n2 : RIBONUCLEOTIDES) {
                for (char n3 : RIBONUCLEOTIDES) {
                    String codon = new String(new char[]{n1, n2, n3});
                    codonTable.put(codon, TranslationUnit.of(codon, codeType));
                }
            }
        }
        return codonTable;
    }

//Exercise 9: Finding a Motif in DNA
    /**
     * Finds all occurrence of the given motif in the given DNA sequence.
     * @param dnaSequence a DNA sequence to examine.
     * @param motif a DNA motif to find.
     * @return a list with the number (not the index!) of the first character of the found motifs.
     */
    public static List<Integer> findAllMotifs(String dnaSequence, String motif) {
        final List<Integer> indices = new ArrayList<>();
        int index = -1;
        while (index != 0) {
            index = dnaSequence.indexOf(motif, index);
            indices.add(++index);
        }
        indices.removeLast();
        return indices;
    }

    /**
     * Finds all occurrence of a motif in a DNA sequence from file. The first line must contain the sequence.
     * @param input an input file with the sequence and the motif in separate lines.
     * @return a list with the number (not the index!) of the first character of the found motifs.
     * @throws IOException if an I/O error occurs.
     */
    public static List<Integer> findAllMotifs(BufferedReader input) throws IOException {
        final String sequence = input.readLine();
        final String motif = input.readLine();
        return findAllMotifs(sequence, motif);
    }

//Exercise 10: Consensus and Profile
    /**
     * Generates the consensus sequence based on the same length sequences of a given FASTA file. It creates a position
     * matrix as well which appears in the output. The matrix contains the counts of a nucleotide in a position in the
     * sequences. If more consensus motifs are possible, any of them may be returned.
     * @param fasta the FASTA file with same length DNA sequences.
     * @return a possible consensus motif and the underlying position matrix.
     * @throws IOException if an I/O error occurs.
     */
    public static String createConsensusSequence(BufferedReader fasta) throws IOException {
        final Map<Character, int[]> posMatrix = new HashMap<>();
        String line;
        int expectedLength = -1;
        final StringBuilder sequence = new StringBuilder();
        while ((line = fasta.readLine()) != null) {
            if (line.startsWith(">")) {
                if (!sequence.isEmpty()) {
                    expectedLength = validateLength(expectedLength, sequence);
                    processSequence(sequence, posMatrix);
                }
                sequence.setLength(0);
            } else {
                sequence.append(line.strip());
            }
        }
        if (!sequence.isEmpty()) {
            expectedLength = validateLength(expectedLength, sequence);
            processSequence(sequence, posMatrix);
        }

        return processPositionMatrix(posMatrix, expectedLength);
    }

    /**
     * This method checks the length of a single FASTA sequence and compares it with the expected nucleotide count. The
     * FASTA file must contain same length sequences.
     * @param expectedLength the expected length of the sequences. It is equal to the length of the first sequence.
     * @param sequence the actual sequence to check.
     * @return the length of the first sequence to set it in the caller method.
     */
    private static int validateLength(int expectedLength, StringBuilder sequence) {
        if (expectedLength == -1) {
            return sequence.length();
        }
        if (sequence.length() != expectedLength) {
            throw new IllegalArgumentException("Sequence must be the same length.");
        }
        return expectedLength;
    }

    /**
     * Updates the position matrix by counting the nucleotides in each position.
     * @param sequence the actual DNA sequence to process.
     * @param posMatrix the position matrix with nucleotide keys to update.
     */
    private static void processSequence(StringBuilder sequence, Map<Character, int[]> posMatrix) {
        final char[] nucleotides = sequence.toString().toUpperCase().toCharArray();
        for (int i = 0; i < nucleotides.length; i++) {
            if (!D_RIBONUCLEOTIDES.contains(nucleotides[i])) {
                throw new IllegalArgumentException("Invalid nucleotide: %s".formatted(nucleotides[i]));
            }
            int[] positions = posMatrix.computeIfAbsent(nucleotides[i], _ -> new int[nucleotides.length]);
            positions[i]++;
        }
    }

    /**
     * Creates the correct output based on the position matrix.
     * @param matrix the matrix with the counts of nucleotides in each position.
     * @param rowLength the length of a row of the matrix (the count of positions).
     * @return a possible consensus sequence and the underlying position matrix.
     */
    private static String processPositionMatrix(Map<Character, int[]> matrix, int rowLength) {
        final StringBuilder result = new StringBuilder(createConsensusMotif(matrix, rowLength));
        matrix.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(nucPositions -> {
                    result.append(nucPositions.getKey()).append(":");
                    int[] positions = nucPositions.getValue();
                    for (int count : positions) {
                        result.append(" ").append(count);
                    }
                    result.append("\n");
                });
        return result.toString().strip();
    }

    /**
     * Generates a possible consensus sequence based on the highest nucleotide count in each position.
     * @param matrix the position matrix with the nucleotides ant their counts.
     * @param rowLength the length of a row of the matrix (the count of positions).
     * @return a possible consensus DNA string.
     */
    @SuppressWarnings({"ConstantConditions"})
    private static String createConsensusMotif(Map<Character,int[]> matrix, int rowLength) {
        final StringBuilder consensusMotif = new StringBuilder();
        for (int i=0; i<rowLength; i++) {
            Map.Entry<Character, int[]> highestOccurrence = null;
            for (Map.Entry<Character, int[]> e : matrix.entrySet()) {
                if (highestOccurrence == null || e.getValue()[i] > highestOccurrence.getValue()[i]) {
                    highestOccurrence = e;
                }
            }
            consensusMotif.append(highestOccurrence.getKey());
        }
        return consensusMotif.append("\n").toString();
    }

//Exercise 11: Mortal Fibonacci Rabbit
    /**
     * Calculates the population of pairs. Each individual has a limited lifespan of {@code lifespan} periods. The
     * individuals become sexually mature after one period and produce one male-female offspring pair every time. The
     * population starts with one immature pair.
     * @param periods the count of the growing period.
     * @param lifespan the lifespan of the pairs measured in periods.
     * @return the population size after the specified number of periods.
     */
    public static BigInteger calculateMortalFibonacciPopulation(int periods, int lifespan) {
        final BigInteger[] ageGroups = new BigInteger[lifespan];
        fillAgeGroups(ageGroups);

        BigInteger offspring = BigInteger.ZERO;
        for (int i = 2; i <= periods; i++) {
            shiftAgeGroups(ageGroups);

            final BigInteger matureOnes = Arrays.stream(ageGroups)
                    .reduce(BigInteger.ZERO, BigInteger::add);

            ageGroups[0] = offspring;

            offspring = matureOnes;
        }

        return Arrays.stream(ageGroups)
                .reduce(BigInteger.ZERO, BigInteger::add);
    }

//Exercise 12: Overlap Graphs
    /**
     * Finds overlapping ends among sequences in a FASTA file and prints the tags of the matching samples. The
     * alignments are directional so tags are not interchangeable.
     * @param fasta the reader of the FASTA file.
     * @param overlap the number of overlapping nucleotides at both ends of the sequences.
     * @return the tags of sequences with overlapping ends.
     * @throws IOException if an I/O error occurs.
     */
    public static String findOverlappingSequences(BufferedReader fasta, int overlap) throws IOException {
        final StringBuilder result = new StringBuilder();
        final List<SequenceEnd> sequenceEnds = createSequenceEndsFromFasta(fasta, overlap);

        for (int i = 0; i < sequenceEnds.size(); i++) {
            final String suffix = sequenceEnds.get(i).suffix;
            for (int j = 0; j < sequenceEnds.size(); j++) {
                final String prefix = sequenceEnds.get(j).prefix;
                if (i != j && suffix.equals(prefix)) {
                    result.append(sequenceEnds.get(i).tag)
                            .append(" ")
                            .append(sequenceEnds.get(j).tag)
                            .append("\n");
                }
            }
        }

        return result.toString().strip();
    }

    /**
     * An immutable structure for sequence ends.
     * @param tag the tag of the FASTA sample.
     * @param prefix the first nucleotides of the sample.
     * @param suffix the last nucleotides of the sample.
     */
    private record SequenceEnd(String tag, String prefix, String suffix){}

    /**
     * Processes the FASTA file and creates the list of DNA sequence prefixes and suffixes.
     * @param fasta the reader of FASTA file.
     * @param overlap the length of nucleotide prefixes and suffixes.
     * @return the ArrayList of immutable SequenceEnd objects.
     * @throws IOException if an I/O error occurs.
     */
    private static List<SequenceEnd> createSequenceEndsFromFasta(BufferedReader fasta, int overlap) throws IOException {
        final List<SequenceEnd> sequenceEnds = new ArrayList<>();
        String line;

        String sequenceTag = "";
        final StringBuilder sequenceBuilder = new StringBuilder();
        while ((line = fasta.readLine()) != null) {
            if (line.startsWith(">")) {
                if (!sequenceBuilder.isEmpty()) {
                    addSequenceEnd(sequenceEnds, sequenceTag, sequenceBuilder, overlap);
                    sequenceBuilder.setLength(0);
                }
                sequenceTag = line.substring(1);
            } else {
                sequenceBuilder.append(line);
            }
        }
        addSequenceEnd(sequenceEnds, sequenceTag, sequenceBuilder, overlap);
        return sequenceEnds;
    }

    /**
     * Creates a new SequenceEnd object based on the specified overlap and adds it to the list.
     * @param sequenceEnds the list of immutable SequenceEnd objects to which new SequenceEnd objects are added.
     * @param sequenceTag the FASTA tag of the sequence.
     * @param sequenceBuilder the DNA sequence itself.
     * @param overlap the number of overlapping nucleotides at both ends of the sequences.
     */
    private static void addSequenceEnd(List<SequenceEnd> sequenceEnds,
                                       String sequenceTag,
                                       StringBuilder sequenceBuilder,
                                       int overlap) {
        sequenceEnds.add(new SequenceEnd(
                sequenceTag,
                        sequenceBuilder.substring(0, overlap),
                        sequenceBuilder.substring(sequenceBuilder.length()-overlap)
        ));
    }

    /**
     * Initialize the starter population with one immature pair.
     * @param ageGroups the population divided different age groups.
     */
    private static void fillAgeGroups(BigInteger[] ageGroups) {
        for (int i = 0; i < ageGroups.length; i++) {
            if (i == 0) {
                ageGroups[i] = BigInteger.ONE;
            } else {
                ageGroups[i] = BigInteger.ZERO;
            }
        }
    }

    /**
     * This method carries out the aging of the population. Each age group shifts to right. The oldest pairs die.
     * @param ageGroups the population divided different age groups.
     */
    private static void shiftAgeGroups(BigInteger[] ageGroups) {
        for (int j = ageGroups.length-1; j > 0; j--) {
            ageGroups[j] = ageGroups[j-1];
        }
        ageGroups[0] = BigInteger.ZERO;
    }

//Exercise 13: Calculating Expected Offspring
    /**
     * This method simply calculates the expected number of offspring displaying the dominant phenotype under monogenic
     * dominant-recessive inheritance. The input must contain the number of couples for each possible genotype
     * combination: AA-AA, AA-Aa, AA-aa, Aa-Aa, Aa-aa, aa-aa respectively. Every couple has exactly two offspring.
     * @param genotypePairs the number of couples for each possible genotype combination.
     * @return the expected number of offspring displaying the dominant phenotype.
     */
    public static double calculateExpectedDominantOffspring(int[] genotypePairs) {
        double AA_AA = genotypePairs[0] * 2 * 1.0;
        double AA_Aa = genotypePairs[1] * 2 * 1.0;
        double AA_aa = genotypePairs[2] * 2 * 1.0;
        double Aa_Aa = genotypePairs[3] * 2 * 0.75;
        double Aa_aa = genotypePairs[4] * 2 * 0.5;
        double aa_aa = genotypePairs[5] * 2 * 0.0;

        return AA_AA + AA_Aa + AA_aa + Aa_Aa + Aa_aa + aa_aa;
    }

//Exercise 14: Finding a Shared Motif
    /**
     * Finds the first longest common sequence among the FASTA sequences.
     * @param fasta the reader used to read the FASTA file.
     * @return the first longest shared motif found.
     */
    public static String findFirstSharedMotif(BufferedReader fasta) throws IOException {
        final List<String> sequences = getSequencesFromFasta(fasta)
                .values()
                .stream()
                .sorted(Comparator.comparing(String::length))
                .toList();

        final String shortestSequence = sequences.getFirst();

        String sharedMotif = "";
        for (int length = shortestSequence.length(); length != sharedMotif.length(); length--) {
            final List<String> substrings = getSameLengthSubstrings(shortestSequence, length-1)
                    .stream()
                    .distinct()
                    .sorted()
                    .toList();
            for (final String substring : substrings) {
                if (sequences.stream().skip(1).allMatch(s -> s.contains(substring))) {
                    sharedMotif = substring;
                    break;
                }
            }
        }

        return sharedMotif;
    }

    /**
     * Reads the DNA sequences from FASTA file.
     * @param fasta the reader used to read the FASTA file.
     * @return the DNA sequences in a map (without tags).
     * @throws IOException if an I/O error occurs.
     */
    private static Map<String, String> getSequencesFromFasta(BufferedReader fasta) throws IOException {
        final Map<String, String> sequences = new HashMap<>();

        String line;
        String tag = null;
        final StringBuilder sequence = new StringBuilder();
        while ((line = fasta.readLine()) != null) {
            if (line.startsWith(">")) {
                if (!sequence.isEmpty()) {
                    sequences.put(tag, sequence.toString());
                    sequence.setLength(0);
                }
                tag = line.substring(1);
            } else {
                sequence.append(line);
            }
        }
        sequences.put(tag, sequence.toString());
        return sequences;
    }

    /**
     * Creates all substrings of a given sequence with the specified length.
     * @param sequence the input sequence to process.
     * @param length the desired length of each substring.
     * @return the list of substrings, each having the specified length.
     */
    private static List<String> getSameLengthSubstrings(String sequence, int length) {
        final List<String> result = new ArrayList<>();

        for (int shift = 0; shift <= sequence.length()-length; shift++) {
            result.add(sequence.substring(shift, shift+length));
        }

        return result;
    }

//Exercise 15: Independent Alleles
    /**
     * Calculates the probability of having at least the specified number of double heterozygous descendants
     * after the given number of generations, starting from a double heterozygous individual. The two genes are assumed
     * to be unlinked and to assort independently. Each descendant has exactly two offspring and mates with another
     * double heterozygous individual. The method uses the binomial distribution and optimizes the calculation by
     * applying the complementary probability when appropriate.
     * @param generation the number of generations to consider
     * @param atLeast the minimum number of double heterozygous descendants required
     * @return the probability of having at least the specified number of double heterozygous descendants
     */
    public static BigDecimal calculateDoubleHeterozygoteProbability(int generation, int atLeast) {
        final int descendants = (int) Math.pow(2, generation);

        BigDecimal probability;
        if (atLeast > descendants/2) {
            probability = BigDecimal.ZERO;
            for (int heterozygoteCount = atLeast; heterozygoteCount <= descendants; heterozygoteCount++) {
                probability = probability.add(
                        probabilityOfExactlyAaBbOffspring(descendants, heterozygoteCount)
                );
            }
        } else {
            probability = BigDecimal.ONE;
            for (int heterozygoteCount = 0; heterozygoteCount <= atLeast-1; heterozygoteCount++) {
                probability = probability.subtract(
                        probabilityOfExactlyAaBbOffspring(descendants, heterozygoteCount)
                );
            }
        }
        return probability;
    }

    /**
     * Calculates the probability of having exactly the specified number of doubly heterozygous (AaBb) individuals among
     * the given descendants.
     * @param descendants the total number of descendants
     * @param heterozygoteCount the exact number of doubly heterozygous descendants
     * @return the probability of having exactly the specified number of doubly heterozygous descendants
     */
    private static BigDecimal probabilityOfExactlyAaBbOffspring(int descendants, int heterozygoteCount) {
        final BigDecimal heterozygoteProbability = new BigDecimal("0.25");
        final BigDecimal counterProbability = BigDecimal.ONE.subtract(heterozygoteProbability);
        return new BigDecimal(MathUtils.combination(descendants, heterozygoteCount))
                .multiply(heterozygoteProbability.pow(heterozygoteCount))
                .multiply(counterProbability.pow(descendants - heterozygoteCount));
    }

//Exercise 16: Finding a Protein Motif
    /**
     * Finds all glycosylation motifs and identifies their positions in the corresponding protein sequences. The protein
     * sequences are automatically downloaded via HTTP from the UniProt database using the provided UniProt IDs.
     * @param uniProtIDs the unique identifiers of the protein sequences in the UniProt database
     * @return the UniProt IDs and the starting positions of the glycosylation motifs in the corresponding sequences
     */
    public static String findGlycosylationMotifs(String... uniProtIDs) throws IOException, InterruptedException {
        final Map<String, String> proteins = new TreeMap<>(downloadUniProtSequences(uniProtIDs)); //for sorted results
        final Pattern glycosylationMotif = Pattern.compile("N[^P][ST][^P]");

        final StringBuilder result = new StringBuilder();

        for (Map.Entry<String, String> protein : proteins.entrySet()) {
            final Matcher matcher = glycosylationMotif.matcher(protein.getValue());
            if (matcher.find()) {
                int startPoint = matcher.start() + 1;   //explicit start point for the next search because the Matcher
                result.append(protein.getKey())         //"consumes" the matched string when lookahead regex is not used
                        .append("\n")
                        .append(startPoint);
                while (matcher.find(startPoint)) {
                    startPoint = matcher.start() + 1;
                    result.append(" ")
                            .append(startPoint);
                }
                result.append("\n");
            }
        }

        return result.toString().strip();
    }

    /**
     * Constructs URIs from the given UniProt IDs and downloads the corresponding protein sequences via HTTP.
     * @param uniProtIDs the unique identifiers of the protein sequences in the UniProt database
     * @return the UniProt ID's and the relevant sequences in a map
     * @throws IOException if an I/O error occurs during the HTTP request or the response status is not 200 (OK)
     * @throws InterruptedException if the HTTP request is interrupted
     */
    private static Map<String, String> downloadUniProtSequences(String... uniProtIDs)
            throws IOException, InterruptedException {
        final StringBuilder fastaBuilder = new StringBuilder();

        for (String uniProtID : uniProtIDs) {
            final URI uri = URI.create(UNIPROT_URL_TEMPLATE.formatted(uniProtID.split("_")[0]));

            final HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofSeconds(20))
                    .GET()
                    .build();

            final HttpResponse<String> response = HTTP_CLIENT.send(
                    request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            if (response.statusCode() != 200) {
                throw new IOException("UniProt returned HTTP " + response.statusCode());
            }

            final String fastaEntry = changeHeader(response.body(), uniProtID);
            fastaBuilder.append(fastaEntry).append("\n");
        }

        final String fasta = fastaBuilder.toString().strip();

        return getSequencesFromFasta(new BufferedReader(new StringReader(fasta)));
    }

    /**
     * Changes the header of a FASTA entry to the specified value.
     * @param fastaEntry the FASTA entry whose header is to be modified
     * @param uniProtID the UniProt ID to set as the new header
     * @return the modified FASTA entry
     */
    private static String changeHeader(String fastaEntry, String uniProtID) {
        return fastaEntry.replaceFirst("^.*", ">" + uniProtID);
    }
}
