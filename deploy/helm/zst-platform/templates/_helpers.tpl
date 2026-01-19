{{- define "zst-platform.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{- define "zst-platform.fullname" -}}
{{- printf "%s" (include "zst-platform.name" .) -}}
{{- end -}}
