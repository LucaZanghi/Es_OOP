package it.unibo.oop.lab.lambda;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static java.util.Collections.emptyList;
import static java.util.Collections.emptyMap;

/**
 * This class will contain four utility functions on lists and maps, of which the first one is provided as example.
 * <br>
 * All such methods take as second argument a functional interface from the Java library (java.util.function).
 * This enables calling them by using the concise lambda syntax, as it's done in the main function.
 * <br>
 * Realize the three methods **WITHOUT** using the Stream library, but only leveraging the lambdas.
 *
 */
public final class LambdaUtilities {

    private LambdaUtilities() {
    }

    /**
     * Duplicates each element of a list, and applies a process to it.
     *
     * @param list
     *            the input list
     * @param op
     *            the process to run on each element
     * @param <T>
     *            element type
     * @return a new list containing, for each element of list, the element and
     *         a processed version
     */
    public static <T> List<T> dup(final List<T> list, final UnaryOperator<T> op) {
        final List<T> l = new ArrayList<>(list.size() * 2);
        list.forEach(t -> {
            l.add(t);
            l.add(op.apply(t));
        });
        return l;
    }

    /**
     * Filters a list based on a predicate, returning a list of Optional values.
     *
     * @param list
     *            input list
     * @param pre
     *            predicate to execute
     * @param <T>
     *            element type
     * @return a list where each value is an Optional, holding the previous
     *         value only if the predicate passes, and an Empty optional
     *         otherwise.
     * //Solo se la valuta  e positiva , altrimenti e' un optional vuoto 
     */
    public static <T> List<Optional<T>> optFilter(final List<T> list, final Predicate<T> pre) {//predicate e il filtro che testa gli elementi, se passano lascia l'ellemento altrimenti lascia null
        /*
         * Suggestion: consider Optional.filter
         */
        final List<Optional<T>> li = new ArrayList<>(); //Optional i contenuto <T> puo essere vuoto(null) o pieno, e quindi bisogna considerare il caso che possa essere vuoto
        list.forEach(temp -> li.add(Optional.ofNullable(temp).filter(pre)));//scorriamo la lista che diamo in input finche possiamo aggiungere il contenuto in li
        //optional.afnullable(temp) --> mette la variabile temporanea in un ambiene chiuso dove se e vuota verra messo null altrimenti il suo valore 
        // .filter(pre); --> Svuota quella cella se non passa il predictate "filter"
        return li;
    }

    /**
     * Groups the elements of a list into categories based on a key function.
     * Raggrupa gli elementi di un elenco in categorie basandosi su una funzione chiave
     * @param list
     *            input list
     * @param op
     *            a function that, for each element, computes a key
     *            Funzione che per ogni elemento calcola la chiave
     * @param <T>
     *            element type
     * @param <R>
     *            key type
     * @return a map that groups into categories each element of the input list,
     *         based on the mapping done by the function
     *         
     *         un mappa di quei gruppi in categorie di ogni elemento del input list basato sul mapping fatto dalla funzione
     */
    public static <R, T> Map<R, Set<T>> group(final List<T> list, final Function<T, R> op) {//Alla fine in se questo metodo prende e raggruppa degli elementi in unico gruppo
        /*
         * Suggestion: consider Map.merge
         */
        final Map<R,Set<T>> map = new HashMap<>();//HashMap permette l'inserimento , oltre cio e compotabile con la genericita
        final BiFunction<Set<T>,Set<T>,Set<T>> union = (s1,s2)->{ //ci sono tre set perche due sono per l'imput e uno per l'uscita
            final var result = new LinkedHashSet<>(s1);//Non possono essere duplicati e hanno un ordine di inserimento
            result.addAll(s2);
            return result;
        };//BiFunction e una lambda che restituisce la unione di due elementi
        list.forEach(temp->map.merge(op.apply(temp), Set.of(temp), union));//sintassi di map merge: chiave , valore , funzione di unione
        return map;
    }

    /**
     * Fills a map with default values for missing keys.
     * Popola la mappa con i valori di default per le chiave perse
     *
     * @param map
     *            input map
     * @param def
     *            the supplier --> Il fornitore
     * @param <V>
     *            element type
     * @param <K>
     *            key type
     * @return a map whose non-present values are filled with the value provided
     *         by the supplier
     * Deve ritornare una mappa i cui valori non presenti vengono riempiti con il valore fornito
     */
    public static <K, V> Map<K, V> fill(final Map<K, Optional<V>> map, final Supplier<V> def) {//Un suppilier e un oggetto che restituisce con una get un altro oggetto di tipo <V >(tipo un plug)
        /*
         * Suggestion: consider Optional.orElse
         *
         * Keep in mind that a map can be iterated through its forEach method
         */
        final Map<K,V> m = new HashMap<>();//Nuova mappa 
        map.forEach((kt, vt)->m.put(kt,vt.orElse(def.get())));//Per ogni k e v di map 
        // inseriamo in m k e v,
        // v e' un optional e quindi chiamiamo orElse che in pratica fa:
        //se dentro c'è un valore inserisce quello se invece v e nulla mette quello tra parentesi
        //e noi tra parantesi abbiamo(def.get) --> def e un tipo supplier che ci da un valore di default con get
        return m;
    }

    /**
     * Program entry point.
     */
    public static void main() {
        final List<Integer> li = IntStream.range(1, 8).boxed().collect(Collectors.toList());
        IO.println(dup(li, x -> x + 100));
        /*
         * [1, 101, 2, 102, 3, 103, 4, 104, 5, 105, 6, 106, 7, 107]
         */
        IO.println(group(li, x -> x % 2 == 0 ? "even" : "odd"));
        /*
         * {odd=[1, 3, 5, 7], even=[2, 4, 6]}
         */
        final List<Optional<Integer>> opt = optFilter(li, x -> x % 3 == 0);
        IO.println(opt);
        /*
         * [Optional.empty, Optional.empty, Optional[3], Optional.empty,
         * Optional.empty, Optional[6], Optional.empty]
         */
        final Map<Integer, Optional<Integer>> map = new HashMap<>();
        for (int i = 0; i < opt.size(); i++) {
            map.put(i, opt.get(i));
        }
        IO.println(fill(map, () -> (int) (-Math.random() * 10)));
        /*
         * {0=-2, 1=-7, 2=3, 3=-3, 4=-7, 5=6, 6=-3}
         */
    }
}
