import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class JavaLexicalAnalyzer {

    // Token classifications based on the proposal's Scope and Expected Output
    public enum TokenType {
        KEYWORD,
        IDENTIFIER,
        INTEGER_LITERAL,
        ASSIGNMENT,       // =
        OPERATOR,         // +, -, *, /, ==, >, <
        SEMICOLON,        // ;
        COMMA,            // ,
        PERIOD,           // .
        LEFT_BRACE,       // {
        RIGHT_BRACE,      // }
        LEFT_PAREN,       // (
        RIGHT_PAREN,      // )
        LEFT_BRACKET,     // [
        RIGHT_BRACKET,    // ]
        ERROR
    }

    // Represents a lexeme and its corresponding token classification
    public static class Token {
        private final String lexeme;
        private final TokenType type;
        private final int line;

        public Token(String lexeme, TokenType type, int line) {
            this.lexeme = lexeme;
            this.type = type;
            this.line = line;
        }

        public String getLexeme() {
            return lexeme;
        }

        public TokenType getType() {
            return type;
        }

        public int getLine() {
            return line;
        }

        @Override
        public String toString() {
            if (type == TokenType.ERROR) {
                return "ERROR Unrecognized symbol '" + lexeme + "'.";
            }
            return String.format("%-15s | %s", lexeme, type);
        }
    }

    // Scanner & Deterministic Finite Automata (DFA) implementation
    public static class Lexer {
        private final String input;
        private int position = 0;
        private int line = 1;

        private static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
            "public", "class", "int", "static", "void", "if", "else", "return"
        ));

        public Lexer(String input) {
            this.input = input;
        }

        public List<Token> tokenize() {
            List<Token> tokens = new ArrayList<>();

            while (position < input.length()) {
                char current = peek();

                // Skip whitespace (spaces, tabs, newlines)
                if (Character.isWhitespace(current)) {
                    if (current == '\n') {
                        line++;
                    }
                    advance();
                    continue;
                }

                // Identifier / Keyword DFA: q0 -> q1 ([A-Za-z_][A-Za-z0-9_]*)
                if (isIdentifierStart(current)) {
                    tokens.add(scanIdentifierOrKeyword());
                    continue;
                }

                // Integer Literal DFA: q0 -> q2 ([0-9]+)
                if (Character.isDigit(current)) {
                    tokens.add(scanIntegerLiteral());
                    continue;
                }

                // Operators, Separators, Delimiters, or Unrecognized Symbols
                tokens.add(scanSymbolOrOperator());
            }

            return tokens;
        }

        private Token scanIdentifierOrKeyword() {
            StringBuilder lexeme = new StringBuilder();
            int startLine = line;

            // Transition q0 -> q1
            lexeme.append(advance());

            // Loop in accepting state q1
            while (position < input.length() && isIdentifierPart(peek())) {
                lexeme.append(advance());
            }

            String word = lexeme.toString();
            if (KEYWORDS.contains(word)) {
                return new Token(word, TokenType.KEYWORD, startLine);
            }
            return new Token(word, TokenType.IDENTIFIER, startLine);
        }

        private Token scanIntegerLiteral() {
            StringBuilder lexeme = new StringBuilder();
            int startLine = line;

            // Transition q0 -> q2
            lexeme.append(advance());

            // Loop in accepting state q2
            while (position < input.length() && Character.isDigit(peek())) {
                lexeme.append(advance());
            }

            return new Token(lexeme.toString(), TokenType.INTEGER_LITERAL, startLine);
        }

        private Token scanSymbolOrOperator() {
            char current = advance();
            int startLine = line;

            switch (current) {
                case '=':
                    if (position < input.length() && peek() == '=') {
                        advance();
                        return new Token("==", TokenType.OPERATOR, startLine);
                    }
                    return new Token("=", TokenType.ASSIGNMENT, startLine);
                case '+':
                case '-':
                case '*':
                case '/':
                case '>':
                case '<':
                    return new Token(String.valueOf(current), TokenType.OPERATOR, startLine);
                case ';':
                    return new Token(";", TokenType.SEMICOLON, startLine);
                case ',':
                    return new Token(",", TokenType.COMMA, startLine);
                case '.':
                    return new Token(".", TokenType.PERIOD, startLine);
                case '{':
                    return new Token("{", TokenType.LEFT_BRACE, startLine);
                case '}':
                    return new Token("}", TokenType.RIGHT_BRACE, startLine);
                case '(':
                    return new Token("(", TokenType.LEFT_PAREN, startLine);
                case ')':
                    return new Token(")", TokenType.RIGHT_PAREN, startLine);
                case '[':
                    return new Token("[", TokenType.LEFT_BRACKET, startLine);
                case ']':
                    return new Token("]", TokenType.RIGHT_BRACKET, startLine);
                default:
                    return new Token(String.valueOf(current), TokenType.ERROR, startLine);
            }
        }

        private boolean isIdentifierStart(char c) {
            return Character.isLetter(c) || c == '_';
        }

        private boolean isIdentifierPart(char c) {
            return Character.isLetterOrDigit(c) || c == '_';
        }

        private char peek() {
            return input.charAt(position);
        }

        private char advance() {
            return input.charAt(position++);
        }
    }

    public static void main(String[] args) {
        // Test Case 1: Sample Input from Proposal
        String sampleCode = "public class Student {\n    int age = 20;\n}";
        System.out.println("=== TEST CASE 1: PROPOSAL SAMPLE INPUT ===");
        analyzeAndPrint(sampleCode);

        // Test Case 2: Error Detection & Extended Rules
        String errorCode = "if (age == 20) {\n    return age + 5 @;\n}";
        System.out.println("\n=== TEST CASE 2: EXTENDED RULES & ERROR HANDLING ===");
        analyzeAndPrint(errorCode);

        // Interactive User Input Mode
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n=== INTERACTIVE MODE ===");
        System.out.println("Enter Java source code (type 'END' on a new line to analyze):");

        StringBuilder userCode = new StringBuilder();
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.equals("END")) {
                break;
            }
            userCode.append(line).append("\n");
        }

        if (userCode.length() > 0) {
            System.out.println("\n=== ANALYSIS RESULT ===");
            analyzeAndPrint(userCode.toString());
        }

        scanner.close();
    }

    private static void analyzeAndPrint(String sourceCode) {
        System.out.println("Source Code:\n" + sourceCode);
        System.out.println("----------------------------------------");
        System.out.printf("%-15s | %s%n", "Lexeme", "Token Type");
        System.out.println("----------------------------------------");

        Lexer lexer = new Lexer(sourceCode);
        List<Token> tokens = lexer.tokenize();

        for (Token token : tokens) {
            System.out.println(token);
        }
        System.out.println("----------------------------------------");
    }
}