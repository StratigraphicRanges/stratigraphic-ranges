package sr.beauti;

import beast.base.evolution.alignment.Taxon;
import sr.evolution.sranges.StratigraphicRange;

class SRBeautiUtil {
    static StratigraphicRange createSRange (String rangeID, String firstOccurrenceID, String lastOccurrenceID) {
        Taxon tfirst = null;
        Taxon tlast = null;

        if (firstOccurrenceID.equals(lastOccurrenceID)) {

            //same taxon java object for both
            tfirst = new Taxon(firstOccurrenceID);
            tlast = tfirst;

        } else {
            tfirst = new Taxon(firstOccurrenceID);
            tlast = new Taxon(lastOccurrenceID);
        }

        StratigraphicRange sr_ = new StratigraphicRange(rangeID, tfirst, tlast);

        return sr_;
    }
}
