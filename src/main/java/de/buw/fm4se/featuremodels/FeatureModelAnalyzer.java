// Modified from the Bauhaus-Universitaet Weimar FM4SE Exercise 2 template by Chowdhari Sai Suresh.
package de.buw.fm4se.featuremodels;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.HashSet;
import java.util.Set;


import de.buw.fm4se.featuremodels.exec.LimbooleExecutor;
import de.buw.fm4se.featuremodels.fm.FeatureModel;

/**
 * This code needs to be implemented by translating FMs to input for Limboole
 * and interpreting the output
 *
 */
public class FeatureModelAnalyzer {

  public static boolean checkConsistent(FeatureModel fm) {
    String formula = FeatureModelTranslator.translateToFormula(fm);
    
    String result;
    try {
      result = LimbooleExecutor.runLimboole(formula, true);
    } catch (Exception e) {
      e.printStackTrace();
      return false;
    }
    if (result.contains("UNSATISFIABLE")) {
      return false;
    }
    return true;
  }
  
  private static boolean isSAT(String formula) {
  try {
    String out = LimbooleExecutor.runLimboole(formula, true); // SAT check
    return !out.contains("UNSAT");
  } catch (Exception e) {
    throw new RuntimeException("Limboole invocation failed for: " + formula, e);
  }
}

private static List<de.buw.fm4se.featuremodels.fm.Feature> allFeatures(FeatureModel fm) {
  List<de.buw.fm4se.featuremodels.fm.Feature> list = new ArrayList<>();
  ArrayDeque<de.buw.fm4se.featuremodels.fm.Feature> st = new ArrayDeque<>();
  st.push(fm.getRoot());
  while(!st.isEmpty()){
    var x = st.pop();
    list.add(x);
    for (var c : x.getChildren()) st.push(c);
  }
  return list;
}

public static List<String> deadFeatureNames(FeatureModel fm) {
  // If FM is inconsistent, every feature is dead (FM ∧ f is UNSAT for all f)
  if (!checkConsistent(fm)) {
    List<String> all = new ArrayList<>();
    for (var f : allFeatures(fm)) all.add(f.getName());
    return all;
  }

  List<String> deadFeatures = new ArrayList<>();
  String phi = FeatureModelTranslator.translateToFormula(fm);
  for (var f : allFeatures(fm)) {
    String q = "(" + phi + ") & (" + f.getName() + ")";  // FM ∧ f
    if (!isSAT(q)) deadFeatures.add(f.getName());        // UNSAT ⇒ dead
  }
  return deadFeatures;
}

public static List<String> mandatoryFeatureNames(FeatureModel fm) {
  // If FM is inconsistent, tests expect no mandatory features
  if (!checkConsistent(fm)) return new ArrayList<>();

  List<String> mandatoryFeatures = new ArrayList<>();
  String phi = FeatureModelTranslator.translateToFormula(fm);

  for (var f : allFeatures(fm)) {
    String q = "(" + phi + ") & (!" + f.getName() + ")"; 
    if (!isSAT(q)) mandatoryFeatures.add(f.getName());   
  }
  return mandatoryFeatures;
}

  public static boolean checkAllProductsPreserved(FeatureModel fm1, FeatureModel fm2) {
  String phi1 = FeatureModelTranslator.translateToFormula(fm1);
  String phi2 = FeatureModelTranslator.translateToFormula(fm2);

  // Feature sets
  java.util.Set<String> F1 = new java.util.HashSet<>();
  for (var f : allFeatures(fm1)) F1.add(f.getName());
  java.util.Set<String> F2 = new java.util.HashSet<>();
  for (var f : allFeatures(fm2)) F2.add(f.getName());

  //  If fm1 has a feature not in fm2 that CAN be true in fm1 → not preserved
  for (String x : F1) {
    if (!F2.contains(x)) {
      if (isSAT("(" + phi1 + ") & (" + x + ")")) return false;
    }
  }

  // Inclusion via counterexample elimination WITHOUT fixing fm2-only features:
  //     We want UNSAT( φ1 ∧ ¬φ2 ). Extra features in fm2 can be chosen freely to satisfy φ2.
  String counter = "(" + phi1 + ") & !" + "(" + phi2 + ")";
  return !isSAT(counter);
}
    // TODO check whether all products of fm1 are also products of fm2
    
    //return false;    
  //}

}
