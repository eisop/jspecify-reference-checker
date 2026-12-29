// Copyright 2026 The JSpecify Authors
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

// A refinement of map.get(key) from map.containsKey(key) or map.put(key, value) does not hold
// after a call to a method of the map that can remove a mapping. The checker assumes that other
// methods are pure, so a call that passes the map to another method keeps the refinement.

import java.util.Map;
import java.util.TreeMap;
import org.jspecify.annotations.NullMarked;

@NullMarked
class MapRefinementInvalidation {
  // Must be rejected: get returns null at run time.
  Object removeAfterContainsKey(Map<String, Object> map, String key) {
    if (map.containsKey(key)) {
      map.remove(key);
      // :: error: (return.type.incompatible)
      return map.get(key);
    }
    return "";
  }

  Object clearAfterPut(Map<String, Object> map, String key) {
    map.put(key, "");
    map.clear();
    // :: error: (return.type.incompatible)
    return map.get(key);
  }

  Object replaceAfterContainsKey(Map<String, Object> map, String key) {
    if (map.containsKey(key)) {
      map.computeIfPresent(key, (k, v) -> null);
      // :: error: (return.type.incompatible)
      return map.get(key);
    }
    return "";
  }

  Object pollAfterContainsKey(TreeMap<String, Object> map, String key) {
    if (map.containsKey(key)) {
      map.pollFirstEntry();
      // :: error: (return.type.incompatible)
      return map.get(key);
    }
    return "";
  }

  <M extends Map<String, Object>> Object typeVariable(M map, String key) {
    if (map.containsKey(key)) {
      map.remove(key);
      // :: error: (return.type.incompatible)
      return map.get(key);
    }
    return "";
  }

  <M extends Object & Map<String, Object>> Object intersectionBound(M map, String key) {
    if (map.containsKey(key)) {
      map.remove(key);
      // :: error: (return.type.incompatible)
      return map.get(key);
    }
    return "";
  }

  Object removeTwice(Map<String, Object> map, String key) {
    if (map.containsKey(key)) {
      Object first = map.remove(key);
      first.toString();
      // :: error: (return.type.incompatible)
      return map.remove(key);
    }
    return "";
  }

  Object castReceiver(Map<String, Object> map, String key) {
    if (map.containsKey(key)) {
      ((TreeMap<String, Object>) map).remove(key);
      // :: error: (return.type.incompatible)
      return map.get(key);
    }
    return "";
  }

  abstract static class MyMap extends TreeMap<String, Object> {
    Object superReceiver(String key) {
      if (this.containsKey(key)) {
        super.remove(key);
        // :: error: (return.type.incompatible)
        return this.get(key);
      }
      return "";
    }
  }

  // Must remain accepted.
  Object containsKey(Map<String, Object> map, String key) {
    if (map.containsKey(key)) {
      return map.get(key);
    }
    return "";
  }

  Object put(Map<String, Object> map, String key) {
    map.put(key, "");
    return map.get(key);
  }

  Object otherMapMutated(Map<String, Object> map, Map<String, Object> other, String key) {
    if (map.containsKey(key)) {
      other.clear();
      return map.get(key);
    }
    return "";
  }

  <M extends Map<String, Object>> Object typeVariableNotMutated(M map, String key) {
    if (map.containsKey(key)) {
      return map.get(key);
    }
    return "";
  }
}
