package sr.beauti;

import beast.base.core.Description;

import beast.base.evolution.alignment.Taxon;
import sr.evolution.sranges.StratigraphicRange;

@Description("Contains SR beauti package common code.")
class SRBeautiUtil {

    /**
     * @param rangeID range ID
     * @param firstOccurrenceID first occurence
     * @param lastOccurrenceID last occurence
     * @return Stratigraphic range object
     */
    static StratigraphicRange createSRange (String rangeID, String firstOccurrenceID, String lastOccurrenceID) {
        Taxon tfirst = null;
        Taxon tlast = null;

        if (firstOccurrenceID.equals(lastOccurrenceID)) {

            //same java object for both taxon (needed for xml idref)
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
