<!--                                                                                  -->
<!-- Copyright 2002-2026 Echo Three, LLC                                              -->
<!--                                                                                  -->
<!-- Licensed under the Apache License, Version 2.0 (the "License");                  -->
<!-- you may not use this file except in compliance with the License.                 -->
<!-- You may obtain a copy of the License at                                          -->
<!--                                                                                  -->
<!--     http://www.apache.org/licenses/LICENSE-2.0                                   -->
<!--                                                                                  -->
<!-- Unless required by applicable law or agreed to in writing, software              -->
<!-- distributed under the License is distributed on an "AS IS" BASIS,                -->
<!-- WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.         -->
<!-- See the License for the specific language governing permissions and              -->
<!-- limitations under the License.                                                   -->
<!--                                                                                  -->

<%@ include file="../../include/taglibs.jsp" %>

<et:partyApplicationEditorUse applicationName="main" applicationEditorUseName="EntityAttributeGuidance"
        var="guidanceEditorUse" commandResultVar="guidanceEditorUseResult" scope="request" logErrors="false" />

<c:if test="${empty guidanceEditorUse or guidanceEditorUse.applicationEditor.editor.editorName == 'TINYMCE'}">
    <%@ include file="../../include/tinyMce.jsp" %>
    <script type="text/javascript">
        document.addEventListener("DOMContentLoaded", function() {
            var mimeTypeChoice = document.getElementById("guidanceMimeTypeChoices");
            var guidance = document.getElementById("guidanceTA");

            if(mimeTypeChoice === null || guidance === null || typeof tinymce === "undefined") {
                return;
            }

            var initializing = false;

            function updateGuidanceEditor() {
                var editor = tinymce.get(guidance.id);

                if(mimeTypeChoice.value === "text/html") {
                    if(!editor && !initializing) {
                        initializing = true;
                        tinymce.init($.extend({}, globalTinyMceProperties, {
                            selector: "#guidanceTA",
                            init_instance_callback: function(editor) {
                                initializing = false;

                                if(mimeTypeChoice.value !== "text/html") {
                                    editor.remove();
                                }
                            }
                        }));
                    }
                } else if(editor && editor.initialized) {
                    editor.save();
                    editor.remove();
                }
            }

            mimeTypeChoice.addEventListener("change", updateGuidanceEditor);
            guidance.form.addEventListener("reset", function() {
                // Read the controls after the form has restored their initial values.
                window.setTimeout(function() {
                    var editor = tinymce.get(guidance.id);

                    if(editor && editor.initialized) {
                        if(mimeTypeChoice.value === "text/html") {
                            editor.setContent(guidance.defaultValue);
                            editor.undoManager.clear();
                            editor.undoManager.add();
                            editor.setDirty(false);
                        } else {
                            editor.remove();
                            guidance.value = guidance.defaultValue;
                        }
                    }

                    updateGuidanceEditor();
                }, 0);
            });

            updateGuidanceEditor();
        });
    </script>
</c:if>
