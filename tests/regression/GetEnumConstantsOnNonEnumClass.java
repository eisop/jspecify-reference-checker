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

// Test case that Class.getEnumConstants() stays nullable on a Class whose type argument is not an
// enum class: java.lang.Enum, or the class of an enum constant with a body.

import java.util.function.Supplier;
import org.jspecify.annotations.NullMarked;

@NullMarked
class GetEnumConstantsOnNonEnumClass {
  enum Plain {
    A
  }

  enum WithBody {
    A {
      @Override
      Object fromBody() {
        // :: error: jspecify_nullness_mismatch
        return getClass().getEnumConstants();
      }

      @Override
      Object fromBodyWithThis() {
        // :: error: jspecify_nullness_mismatch
        return this.getClass().getEnumConstants();
      }

      @Override
      Object declaringClass() {
        return getDeclaringClass().getEnumConstants();
      }
    };

    abstract Object fromBody();

    abstract Object fromBodyWithThis();

    abstract Object declaringClass();

    Object fromEnumClass() {
      // Accepted although `this` can be a constant with a body: the type does not tell.
      return getClass().getEnumConstants();
    }
  }

  Object literalJavaLangEnum() {
    // :: error: jspecify_nullness_mismatch
    return Enum.class.getEnumConstants();
  }

  Object rawEnum(Class<Enum> c) {
    // :: error: jspecify_nullness_mismatch
    return c.getEnumConstants();
  }

  Object enumOfWildcard(Class<Enum<?>> c) {
    // :: error: jspecify_nullness_mismatch
    return c.getEnumConstants();
  }

  Supplier<Object> javaLangEnumReference() {
    // :: error: (methodref.return.invalid)
    return Enum.class::getEnumConstants;
  }

  Object literalEnum() {
    return Plain.class.getEnumConstants();
  }

  Object literalEnumWithBody() {
    return WithBody.class.getEnumConstants();
  }

  Supplier<Object> enumReference() {
    return Plain.class::getEnumConstants;
  }

  Object wildcard(Class<? extends Enum<?>> c) {
    return c.getEnumConstants();
  }

  Object rawWildcard(Class<? extends Enum> c) {
    return c.getEnumConstants();
  }

  Object enumWildcard(Class<? extends Plain> c) {
    return c.getEnumConstants();
  }

  <E extends Enum<E>> Object typeVariable(Class<E> c) {
    return c.getEnumConstants();
  }

  <E extends Enum<E> & Runnable> Object intersection(Class<E> c) {
    return c.getEnumConstants();
  }

  <C extends Class<? extends Enum<?>>> Object classTypeVariable(C c) {
    return c.getEnumConstants();
  }

  Object declaringClass(Plain p) {
    return p.getDeclaringClass().getEnumConstants();
  }
}
