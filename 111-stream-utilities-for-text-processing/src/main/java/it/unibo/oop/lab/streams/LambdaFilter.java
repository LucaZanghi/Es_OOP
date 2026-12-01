package it.unibo.oop.lab.streams;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.Toolkit;
import java.io.Serial;
import java.io.StreamTokenizer;
import java.io.StringReader;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.xml.stream.util.StreamReaderDelegate;

/**
 * Modify this small program adding new filters.
 * Realize this exercise using as much as possible the Stream library.
 * <br>
 * 1) Convert to lowercase
 * <br>
 * 2) Count the number of chars
 * <br>
 * 3) Count the number of lines
 * <br>
 * 4) List all the words in alphabetical order
 * <br>
 * 5) Write the count for each word, e.g. "word word pippo" should output "pippo -> 1 word -> 2"
 *
 */
public final class LambdaFilter extends JFrame {

    @Serial
    private static final long serialVersionUID = 1760990730218643730L;

    private enum Command {
        /**
        * Commands.
        */

        //Sono enum --> Enumerazioni(enumerare, elencare) , in sostanza solo un accoppiata di una stringa con una funzione
        IDENTITY("No modifications", Function.identity()),
        
        TO_LOWER("To Lower case", String::toLowerCase),//:: due punti significa "method reference": servono a dire "prendi questo metodo e usalo come funzione" 
        
        COUNT_CHARS("Count chars",s -> Integer.toString(s.length())),//ci da la lunghezza con ogni singolo carattere usato
        
        COUNT_LINES("Count lines",s->Long.toString(s.chars().filter(e->e=='\n').count()+1)),
        
        ORDER("Order", s -> Arrays.stream //Array stream trasformiamo quell arrey di parole in una catena di elementi(stream)
        (s.split("(\\s|\\p{Punct})+"))   //s e il testo e con split viene diviso, per /s in uno spazio bianco(tab a capo o spazio) oppure(|) \p{Punct} per un segno di punteggiattura(, : ; ! ?)
        .sorted()                               //ordiniamo le parole
        .collect                                //collected chiude lo stream e raccoglie il risultato 
        (Collectors.
            joining("\n"))),         //Riunisce tutte le parola in una unica stringa mettendo un a capo tra una parole e latra 
        

        COUNT_REPETER_WORD("Count Word Repeter",
        s->Arrays.stream(s.split("(\\s|\\p{Punct})+"))   //Come prima facciamo una Array Stream(catena con tutti i caratteri) e li splittiamo in prossimita di \n e punteggiatura
        .collect(Collectors                                    //Cio che abbiamo guadagnato
            .groupingBy(                                       //.groupingby fa ragruppa gli elementi della catena che abbiamo diviso
                Function.identity()                            //key: la parola stessa che abbiamo diviso dalla catena
                ,Collectors.counting()))                       //valore: volte compare nella catena
            .entrySet().stream()                               //l'inseme del set parola + counting lo facciamo diventare uno stream a sua volta
            .map(e->e.getKey() + "->" + e.getValue())          //trasformo ogni stringa in una coppia "parola->numero"
                .collect(Collectors.joining("\n"))); //Uniamo il risultato finale in una stringa dove il separatore fra gli elementi(.joinning) e' \n
        
        private final String commandName;
        private final Function<String, String> fun;

        Command(final String name, final Function<String, String> process) {
            commandName = name;
            fun = process;
        }

        @Override
        public String toString() {
            return commandName;
        }

        String translate(final String s) {
            return fun.apply(s);
        }
    }

    private LambdaFilter() {
        super("Lambda filter GUI");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        final JPanel panel1 = new JPanel();
        final LayoutManager layout = new BorderLayout();
        panel1.setLayout(layout);
        final JComboBox<Command> combo = new JComboBox<>(Command.values());
        panel1.add(combo, BorderLayout.NORTH);
        final JPanel centralPanel = new JPanel(new GridLayout(1, 2));
        final JTextArea left = new JTextArea();
        left.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        
        //Text area
        final JTextArea right = new JTextArea();
        right.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        right.setEditable(false);
        centralPanel.add(left);
        centralPanel.add(right);
        panel1.add(centralPanel, BorderLayout.CENTER);

        /*String text =right.getText().trim(" ");
        StreamTokenizer st = new StreamTokenizer(new StringReader(text));
        int conta=0;
        for(st.nextToken() !=StreamTokenizer.TT_EOF){
            conta++;
        }*/

        final JButton apply = new JButton("Apply");
        apply.addActionListener(ev ->
            right.setText(
                ((Command) Objects.requireNonNull(combo.getSelectedItem()))
                    .translate(left.getText())
            )
        );
        //Pannello di sinistra dove copia il testo
        panel1.add(apply, BorderLayout.SOUTH);
        setContentPane(panel1);
        final Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        final int sw = (int) screen.getWidth();
        final int sh = (int) screen.getHeight();
        setSize(sw / 4, sh / 4);
        setLocationByPlatform(true);
    }

    /**
     * Program entry point.
     */
    public static void main() {
        final LambdaFilter gui = new LambdaFilter();
        gui.setVisible(true);
    }
}
