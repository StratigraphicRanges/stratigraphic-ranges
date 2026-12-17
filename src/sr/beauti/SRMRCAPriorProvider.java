package sr.beauti;

import beast.base.core.Description;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;

import beast.base.evolution.alignment.Taxon;
import beast.base.evolution.alignment.TaxonSet;
import beast.base.evolution.tree.Tree;
import beast.base.inference.Distribution;
import beast.base.inference.MCMC;
import beast.base.inference.State;
import beast.base.inference.StateNode;
import beast.base.inference.StateNodeInitialiser;
import beastfx.app.beauti.PriorListInputEditor;
import beastfx.app.beauti.PriorProvider;
import beastfx.app.inputeditor.BeautiDoc;
import sr.evolution.sranges.StratigraphicRange;
import sr.evolution.tree.RandomSRangeTree;
import sr.evolution.tree.SRTree;
import sr.math.distributions.SRMRCAPrior;

import beast.base.evolution.tree.TraitSet;

@Description("Contains SR beauti I/O functions (used by SR prior editor).")
public class SRMRCAPriorProvider implements PriorProvider {

    /**
    * this override prevent the prior to show in priors list
    * (when clicking '+ Add Prior' to add a new prior)
    */
	@Override
	public boolean canProvidePrior(BeautiDoc doc) {
		return false;
	}

	/**
	 * Perform SR related I/O and show dialog editor
	 */
	@Override
	public List<Distribution> createDistribution(BeautiDoc doc) {
        SRTree srtree = getTree(doc);
        RandomSRangeTree randomtree = getRandomTree(doc);

        try {

            ArrayList<StratigraphicRange> stratigraphicRanges = deepcopy(getStratigraphicRanges(srtree));

            if (!srtree.hasDateTrait()) {
                Alert alert = new Alert( Alert.AlertType.INFORMATION, "Tip dates are not set. Enable tip dates in Tree tab", ButtonType.OK);
                alert.setTitle("Information");
                alert.setHeaderText(null); // Removes the default "Confirmation" header box
                Optional<ButtonType> result = alert.showAndWait();

                List<Distribution> selectedPlugins = new ArrayList<>();
                return selectedPlugins;
            }

            TraitSet traitset = srtree.getDateTrait();
            traitset.initAndValidate();
            SRDate.init(traitset);

            StratigraphicRangeDialog dlg = new StratigraphicRangeDialog(stratigraphicRanges, getTaxa(srtree, doc), doc);
            if (!dlg.showDialog()) {
                return null;
            }

            setStratigraphicRanges(stratigraphicRanges, srtree, randomtree);

        } catch (Exception e) {
            System.out.println("Error occured during sRanges edition: "+e);
        }

        SRMRCAPrior prior = new SRMRCAPrior();
        prior.treeInput.setValue(srtree, prior);

        // this sets up the type
        //prior.distInput.setValue(new OneOnX(), prior);
        // this removes the parametric distribution
        //prior.distInput.setValue(null, prior);

        List<Distribution> selectedPlugins = new ArrayList<>();
        selectedPlugins.add(prior);
        PriorListInputEditor.addCollapsedID(prior.getID());
        return selectedPlugins;
    }
	
	/**
	 * Get label
	 */
	@Override
	public String getDescription() {
		return "Stratigraphic Ranges MRCA prior";
	}

    /**
     * Get list of taxa
     *
     * @param tree
     * @param doc
     * @return list of taxon
     */
    private Set<Taxon> getTaxa(SRTree tree, BeautiDoc doc) {
        Set<Taxon> tset = new HashSet<>();
        String [] taxa = null;
        if (tree.m_taxonset.get() != null) {
        	try {
            	TaxonSet set = tree.m_taxonset.get();
        		set.initAndValidate();
            	taxa = set.asStringList().toArray(new String[0]);
        	} catch (Exception e) {
            	taxa = tree.getTaxaNames();
			}
        } else {
        	taxa = tree.getTaxaNames();
        }
        
        for (String taxon : taxa) {
            tset.add(doc.getTaxon(taxon));
        }
        return tset;
    }

    /**
     * Retrieve Sranges
     *
     * @param srtree
     * @return list of stratigraphic range
     */
    private ArrayList<StratigraphicRange> getStratigraphicRanges(SRTree srtree) {
        ArrayList<StratigraphicRange> stratigraphicRanges = (ArrayList<StratigraphicRange>) srtree.stratigraphicRangeInput.get();
        return stratigraphicRanges;
    }

    /**
     * Retrieve tree
     *
     * @param doc
     * @return tree
     */
    SRTree getTree(BeautiDoc doc) {
        SRTree srtree = null;

        List<Tree> trees = new ArrayList<>();
        //doc.scrubAll(true, false);
        State state = (State) doc.pluginmap.get("state");
        for (StateNode node : state.stateNodeInput.get()) {
            if (node instanceof Tree) {
                trees.add((Tree) node);
            }
        }
        assert trees.size() == 1; //tree should have been linked at this stage, so we expect only one tree in the list
        srtree = (SRTree) trees.get(0);

        return srtree;
    }

    /**
     * Save Sranges in the tree and in the random tree
     *
     * @param stratigraphicRanges
     * @param srtree
     * @param randomtree
     */
    private void setStratigraphicRanges(ArrayList<StratigraphicRange> stratigraphicRanges, SRTree srtree, RandomSRangeTree randomtree) {

        srtree.stratigraphicRangeInput.get().clear();
        for (StratigraphicRange sr : stratigraphicRanges) {
            srtree.stratigraphicRangeInput.get().add(sr);
        }

        randomtree.stratigraphicRangeInput.get().clear();
        for (StratigraphicRange sr : stratigraphicRanges) {
            randomtree.stratigraphicRangeInput.get().add(sr);
        }
    }

    /**
     * Get random tree
     *
     * @param doc
     * @return random tree
     */
    RandomSRangeTree getRandomTree(BeautiDoc doc) {
        RandomSRangeTree rtree = null;

        MCMC m = (MCMC) doc.mcmc.get();
        for (StateNodeInitialiser s : m.initialisersInput.get()) {
            if (s instanceof sr.evolution.tree.RandomSRangeTree) {
                rtree = (RandomSRangeTree) s;
            }
        }

        return rtree;
    }

    /**
     * Male a separate copy of Sranges
     *
     * @param SRs Sranges to be copied
     * @return Sranges copy
     */
    ArrayList<StratigraphicRange> deepcopy(ArrayList<StratigraphicRange> SRs) {

        ArrayList<StratigraphicRange> stratigraphicRanges = new ArrayList<StratigraphicRange>();

        for (StratigraphicRange sr : SRs) {

            Taxon tf = new Taxon(sr.getFirstOccurrenceID());
            Taxon tl = new Taxon(sr.getLastOccurrenceID());

            StratigraphicRange srCpy = new StratigraphicRange(sr.getID(), tf, tl);
            srCpy.initAndValidate();

            stratigraphicRanges.add(srCpy);
        }

        return stratigraphicRanges;
    }
}
