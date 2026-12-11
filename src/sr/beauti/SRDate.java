package sr.beauti;

import beast.base.evolution.tree.TraitSet;

class SRDate {
    public static TraitSet traitset;

    public static void init(TraitSet ts) {
        traitset = ts;
    }

    public static boolean checkRangeConsistency(String firstOccurrenceID, String lastOccurrenceID) {

        if (getAge(firstOccurrenceID).compareTo(getAge(lastOccurrenceID))<0) {
            return false;
        } else {
            return true;
        }
    }

    public static String getAge(String id) {
        String age = traitset.getStringValue(id);
        //Double age = traitset.getValue(id);
        return age;
    }

    public static void test(String id) {
        String age_s = traitset.getStringValue(id);
        Double age_d = traitset.getValue(id);

        System.out.println("age_s => "+age_s);
        System.out.println("age_d => "+age_d);
    }

    /* obsolete
    // a_b_12.23 => 12.23
    public static String getAge(String id) {
        int i = id.lastIndexOf("_");
        String age = id.substring(i+1);
        return age;
    }
    */
}
