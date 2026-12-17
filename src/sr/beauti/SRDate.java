package sr.beauti;

import beast.base.core.Description;

import beast.base.evolution.tree.TraitSet;

@Description("Contains SR beauti package age related functions.")
class SRDate {
    public static TraitSet traitset;

    /**
     * @param ts
     */
    public static void init(TraitSet ts) {
        traitset = ts;
    }

    /**
     * @param firstOccurrenceID
     * @param lastOccurrenceID
     * @return true if range is consistent, false otherwise.
     */
    public static boolean checkRangeConsistency(String firstOccurrenceID, String lastOccurrenceID) {

        if (getAge(firstOccurrenceID) > getAge(lastOccurrenceID)) {
            return false;
        } else {
            return true;
        }
    }

    /**
     * @param id taxon ID
     * @return age
     */
    public static Double getAge(String id) {
        Double age = traitset.getValue(id);
        return age;
    }

    /**
     * Shows difference between getStringValue() and getValue() methods
     *
     * @param id
     */
    public static void test_traitset_methods(String id) {
        String age_s = traitset.getStringValue(id);
        Double age_d = traitset.getValue(id);

        System.out.println("age_s => "+age_s);
        System.out.println("age_d => "+age_d);
    }
}
