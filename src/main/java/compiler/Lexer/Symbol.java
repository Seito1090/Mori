package compiler.Lexer;

public class Symbol {
    private final String Token;
    private final String Attribute;

    public Symbol(String token, String attribute){
        this.Token = token;
        this.Attribute = attribute;
    }

    // Getters
    public String getToken(){ return this.Token; }
    public String getAttribute(){ return this.Attribute; }

    // Helper <Token, value>
    public void printSymbol(){
        System.out.println('<' + this.Token + ',' + this.Attribute + '>');
    }

    public boolean equals(String Token, String Attribute){
        return Token.equals(this.Token) && Attribute.equals(this.Attribute);
    }

    public boolean equals(String Token){
        return Token.equals(this.Token);
    }

}
