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

// Test case that the special cases for Map.containsKey, Map.put, a loop over Map.keySet, and
// AnnotatedElement.isAnnotationPresent also apply to a call on an implicit `this`.

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.util.Map;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
abstract class MapMethodsOnImplicitThis implements Map<String, Object> {
  Object noCheck(String key) {
    // :: error: jspecify_nullness_mismatch
    return get(key);
  }

  Object containsKeyImplicit(String key) {
    if (containsKey(key)) {
      return get(key);
    }
    return "";
  }

  Object containsKeyImplicitThenExplicit(String key) {
    if (containsKey(key)) {
      return this.get(key);
    }
    return "";
  }

  Object containsKeyExplicitThenImplicit(String key) {
    if (this.containsKey(key)) {
      return get(key);
    }
    return "";
  }

  Object containsKeyOtherKey(String key, String other) {
    if (containsKey(key)) {
      // :: error: jspecify_nullness_mismatch
      return get(other);
    }
    return "";
  }

  Object containsKeyOtherMap(Map<String, Object> other, String key) {
    if (containsKey(key)) {
      // :: error: jspecify_nullness_mismatch
      return other.get(key);
    }
    return "";
  }

  Object negatedContainsKey(String key) {
    if (!containsKey(key)) {
      // :: error: jspecify_nullness_mismatch
      return get(key);
    }
    return get(key);
  }

  Object putImplicit(String key, Object value) {
    put(key, value);
    return get(key);
  }

  Object keySetLoop() {
    for (String key : keySet()) {
      return get(key);
    }
    return "";
  }

  Object keySetLoopExplicitThenImplicit() {
    for (String key : this.keySet()) {
      return get(key);
    }
    return "";
  }

  Object keySetLoopImplicitThenExplicit() {
    for (String key : keySet()) {
      return this.get(key);
    }
    return "";
  }

  Object keySetLoopOtherMap(Map<String, Object> other) {
    for (String key : other.keySet()) {
      // :: error: jspecify_nullness_mismatch
      return get(key);
    }
    return "";
  }

  Object keySetLoopOfThisOtherMap(Map<String, Object> other) {
    for (String key : keySet()) {
      // :: error: jspecify_nullness_mismatch
      return other.get(key);
    }
    return "";
  }

  class Inner {
    Object containsKeyOnOuter(String key) {
      if (containsKey(key)) {
        return get(key);
      }
      return "";
    }

    Object keySetLoopOnOuter() {
      for (String key : keySet()) {
        return get(key);
      }
      return "";
    }
  }

  // `this` and the enclosing instance are different maps.
  abstract class InnerMap implements Map<String, Object> {
    Object keySetLoopOfOuterThenImplicit() {
      for (String key : MapMethodsOnImplicitThis.this.keySet()) {
        // :: error: jspecify_nullness_mismatch
        return get(key);
      }
      return "";
    }

    Object keySetLoopOfOuterThenExplicit() {
      for (String key : MapMethodsOnImplicitThis.this.keySet()) {
        // :: error: jspecify_nullness_mismatch
        return this.get(key);
      }
      return "";
    }

    Object keySetLoopImplicitThenOuter() {
      for (String key : keySet()) {
        // :: error: jspecify_nullness_mismatch
        return MapMethodsOnImplicitThis.this.get(key);
      }
      return "";
    }

    Object keySetLoopOfOuterThenOuter() {
      for (String key : MapMethodsOnImplicitThis.this.keySet()) {
        return MapMethodsOnImplicitThis.this.get(key);
      }
      return "";
    }
  }

  @NullMarked
  abstract static class NullableValues implements Map<String, @Nullable Object> {
    Object containsKeyImplicit(String key) {
      if (containsKey(key)) {
        // :: error: jspecify_nullness_mismatch
        return get(key);
      }
      return "";
    }

    Object keySetLoop() {
      for (String key : keySet()) {
        // :: error: jspecify_nullness_mismatch
        return get(key);
      }
      return "";
    }
  }

  @NullMarked
  abstract static class Annotated implements AnnotatedElement {
    <A extends Annotation> A noCheck(Class<A> annotationClass) {
      // :: error: jspecify_nullness_mismatch
      return getAnnotation(annotationClass);
    }

    <A extends Annotation> A isAnnotationPresentImplicit(Class<A> annotationClass, A other) {
      if (isAnnotationPresent(annotationClass)) {
        return getAnnotation(annotationClass);
      }
      return other;
    }
  }
}
