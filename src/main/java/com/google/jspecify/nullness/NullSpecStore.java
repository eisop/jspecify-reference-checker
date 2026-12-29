// Copyright 2021 The JSpecify Authors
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

package com.google.jspecify.nullness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;
import org.checkerframework.dataflow.cfg.node.MethodInvocationNode;
import org.checkerframework.dataflow.expression.JavaExpression;
import org.checkerframework.dataflow.expression.MethodCall;
import org.checkerframework.dataflow.expression.SuperReference;
import org.checkerframework.dataflow.expression.ThisReference;
import org.checkerframework.dataflow.util.NodeUtils;
import org.checkerframework.framework.flow.CFAbstractStore;
import org.checkerframework.framework.flow.CFValue;
import org.checkerframework.framework.type.GenericAnnotatedTypeFactory;
import org.checkerframework.javacutil.ElementUtils;

final class NullSpecStore extends CFAbstractStore<CFValue, NullSpecStore> {
  NullSpecStore(NullSpecAnalysis analysis, boolean sequentialSemantics) {
    super(analysis, sequentialSemantics);
  }

  NullSpecStore(NullSpecStore other) {
    super(other);
  }

  /**
   * The methods of {@link java.util.Map} and its subtypes that can remove a mapping or change the
   * value of a key, so that a refinement of {@code map.get(key)} from {@code map.containsKey(key)}
   * or {@code map.put(key, value)} no longer holds.
   */
  private static final Set<String> MAP_MUTATORS =
      new HashSet<>(
          Arrays.asList(
              "remove",
              "clear",
              "replace",
              "replaceAll",
              "compute",
              "computeIfPresent",
              "merge",
              "pollFirstEntry",
              "pollLastEntry"));

  /**
   * Removes the refinements of method calls on the receiver of a call to a method of {@link
   * java.util.Map} that can remove a mapping. This checker assumes that methods are pure ({@code
   * -AassumePure}), so the store keeps the refinements of method calls after any other call.
   */
  @Override
  public void updateForMethodCall(
      MethodInvocationNode methodInvocationNode,
      GenericAnnotatedTypeFactory<CFValue, NullSpecStore, ?, ?> atypeFactory,
      CFValue val) {
    super.updateForMethodCall(methodInvocationNode, atypeFactory, val);
    // This must come after the call of the superclass's method, which stores the value of this
    // call:
    // in `m.remove(k); m.remove(k)`, the second call returns null even if the first one does not.
    if (isMapMutator(methodInvocationNode, atypeFactory)) {
      JavaExpression receiver =
          JavaExpression.fromNode(
              NodeUtils.removeCasts(methodInvocationNode.getTarget().getReceiver()));
      List<MethodCall> toRemove = new ArrayList<>();
      for (MethodCall call : methodCallExpressions.keySet()) {
        if (isSameObject(call.getReceiver(), receiver)) {
          toRemove.add(call);
        }
      }
      for (MethodCall call : toRemove) {
        methodCallExpressions.remove(call);
      }
    }
  }

  /**
   * Returns true if the given receivers are equal, or if one of them is {@code this} and the other
   * one is {@code super}.
   *
   * @param a a receiver
   * @param b a receiver
   * @return true if the given receivers are the same object
   */
  private static boolean isSameObject(JavaExpression a, JavaExpression b) {
    return a.equals(b)
        || (a instanceof ThisReference && b instanceof SuperReference)
        || (a instanceof SuperReference && b instanceof ThisReference);
  }

  /**
   * Returns true if the given call is to a method of {@link java.util.Map} that can remove a
   * mapping or change the value of a key.
   *
   * @param node a method invocation
   * @param atypeFactory the type factory
   * @return true if the call is to a mutating method of a map
   */
  private static boolean isMapMutator(
      MethodInvocationNode node, GenericAnnotatedTypeFactory<?, ?, ?, ?> atypeFactory) {
    ExecutableElement method = node.getTarget().getMethod();
    if (ElementUtils.isStatic(method)
        || !MAP_MUTATORS.contains(method.getSimpleName().toString())) {
      return false;
    }
    ProcessingEnvironment env = atypeFactory.getProcessingEnv();
    TypeElement map = env.getElementUtils().getTypeElement("java.util.Map");
    Types types = env.getTypeUtils();
    TypeMirror receiverType = node.getTarget().getReceiver().getType();
    // Do not erase the receiver's type: the erasure of an intersection type is only its first
    // bound.
    return map != null && types.isSubtype(receiverType, types.erasure(map.asType()));
  }

  /**
   * Stores refinements for method calls regardless of the {@code permitNondeterministic} flag.
   *
   * <p>This checker deliberately refines method calls: for example, {@code map.containsKey(key)}
   * refines future {@code map.get(key)} calls, and {@code if (foo.bar() != null) foo.bar().baz()}
   * is expected to typecheck. While not sound in general, rejecting these would cause false
   * positives on ordinary code.
   */
  @Override
  protected boolean shouldInsert(
      JavaExpression expr, CFValue value, boolean permitNondeterministic) {
    return super.shouldInsert(expr, value, /* permitNondeterministic= */ true);
  }
}
