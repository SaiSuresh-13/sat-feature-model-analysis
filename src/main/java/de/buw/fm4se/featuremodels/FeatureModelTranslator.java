// Modified from the Bauhaus-Universitaet Weimar FM4SE Exercise 2 template by Chowdhari Sai Suresh.
package de.buw.fm4se.featuremodels;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import de.buw.fm4se.featuremodels.fm.CrossTreeConstraint;
import de.buw.fm4se.featuremodels.fm.Feature;
import de.buw.fm4se.featuremodels.fm.FeatureModel;
import de.buw.fm4se.featuremodels.fm.GroupKind;

public class FeatureModelTranslator {

  // --- tiny helpers for Limboole syntax ---
  private static String P(String s){ return "(" + s + ")"; }
  private static String NOT(String s){ return "!" + P(s); }
  private static String IMPL(String a, String b){ return P(a) + " -> " + P(b); }
  private static String OR(List<String> xs){
    if (xs.isEmpty()) return "0";
    StringBuilder sb = new StringBuilder();
    for (int i=0;i<xs.size();i++){
      if (i>0) sb.append(" | ");
      sb.append(P(xs.get(i)));
    }
    return sb.toString();
  }
  private static void ADD(StringBuilder sb, String clause){
    if (sb.length() > 0) sb.append(" &\n");
    sb.append(P(clause));
  }

  /** Task 1: Translate FM to a single Limboole formula */
  public static String translateToFormula(FeatureModel fm) {
    StringBuilder sb = new StringBuilder();
    Feature root = fm.getRoot();

    // 1) Root must be present
    ADD(sb, root.getName());

    // 2) Walk the tree for edges, mandatory, and groups
    ArrayDeque<Feature> st = new ArrayDeque<>();
    st.push(root);
    while (!st.isEmpty()) {
      Feature p = st.pop();

      // Group constraints on children of p (OR / XOR) – driven by the parent
      GroupKind gk = p.getChildGroupKind();
      List<Feature> kids = p.getChildren();
      if ((gk == GroupKind.OR || gk == GroupKind.XOR) && !kids.isEmpty()) {
        List<String> names = new ArrayList<>();
        for (Feature k : kids) names.add(k.getName());
        // p -> (g1 | ... | gn)
        ADD(sb, IMPL(p.getName(), OR(names)));
      }
      if (gk == GroupKind.XOR) {
        // pairwise at-most-one: !(gi & gj)
        for (int i = 0; i < kids.size(); i++) {
          for (int j = i + 1; j < kids.size(); j++) {
            ADD(sb, NOT(P(kids.get(i).getName() + " & " + kids.get(j).getName())));
          }
        }
      }

      // Parent–child relations + mandatory children
      for (Feature c : kids) {
        // child -> parent
        ADD(sb, IMPL(c.getName(), p.getName()));
        // if child is mandatory: parent -> child
        if (c.isMandatory()) {
          ADD(sb, IMPL(p.getName(), c.getName()));
        }
        st.push(c);
      }
    }

    // 3) Cross-tree constraints (REQUIRES / EXCLUDES)
    for (CrossTreeConstraint ctc : fm.getConstraints()) {
      String L = ctc.getLeft().getName();
      String R = ctc.getRight().getName();
      if (ctc.getKind() == CrossTreeConstraint.Kind.REQUIRES) {
        // A -> B
        ADD(sb, IMPL(L, R));
      } else if (ctc.getKind() == CrossTreeConstraint.Kind.EXCLUDES) {
        // A -> !B  (equivalently: !(A & B))
        ADD(sb, IMPL(L, "!" + P(R)));
      }
    }

    return sb.toString();
  }
}