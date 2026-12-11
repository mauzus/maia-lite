# Maia-3 model provenance

Mobile Maia bundles an ONNX conversion of the released Maia-3 model so that
all play and analysis can run offline. Stable bundles the 79M model; the Maia
Lite fork builds one app per model size (see "Maia Lite size variants").

## Upstream source

- Project: <https://github.com/CSSLab/maia3>
- Source revision: `1e13597c42d4858b7cfd7cfdae01e297263364b2`
- Checkpoint repository: <https://huggingface.co/UofTCSSLab/Maia3-79M>
- Checkpoint repository revision: `a107d6ceb7b298cb04ae1da4edffe2939858b894`
- Checkpoint file: `maia3-79m.pt`
- Checkpoint size: `315651851` bytes
- Checkpoint SHA-256:
  `3fc6181d5db789b45a15305732148757ae74efa3e0028e81ba335b462dac45c2`
- License: GNU Affero General Public License v3.0

The model card identifies the file as the released Maia3-79M checkpoint and
applies the AGPL-3.0 license to the model repository. The Maia-3 source
repository is licensed under the same license.

## Bundled conversion

- File: `assets/models/maia3-79m.onnx`
- Size: `316034244` bytes
- SHA-256:
  `3454b03ae78baa64a87b345fdb1a457265d912caec531039b074f07eda0d8010`
- ONNX producer: PyTorch `2.2.2`
- ONNX IR version: `8`
- ONNX opset: `17`

The ONNX file is a converted form of the upstream checkpoint. It does not add
training data or change the learned weights. It remains covered by Maia-3's
AGPL-3.0 license.

## Reproduction

Create an isolated Python 3.12 environment, install the pinned packages in
`tool/requirements-maia3-onnx.txt`, and install the pinned Maia-3 source:

```sh
python3.12 -m venv .venv-maia-export
. .venv-maia-export/bin/activate
python -m pip install -r tool/requirements-maia3-onnx.txt
python -m pip install \
  "git+https://github.com/CSSLab/maia3.git@1e13597c42d4858b7cfd7cfdae01e297263364b2"
```

Download `maia3-79m.pt` from the pinned checkpoint revision and verify its
SHA-256 digest before placing it in the Hugging Face cache used by Maia-3. Then
run:

```sh
python tool/export_maia3_onnx.py \
  --model maia3-79m \
  --output assets/models/maia3-79m.onnx
shasum -a 256 assets/models/maia3-79m.onnx
```

The exporter loads the checkpoint locally, exports with opset 17, validates
the ONNX graph, and compares ONNX Runtime outputs with the PyTorch outputs. A
clean re-export from the revisions and package versions above produced a file
that was byte-for-byte identical to the bundled ONNX file.

## Maia Lite size variants

The Maia Lite fork builds one app per model size — "Maia Lite 3M",
"Maia Lite 5M", "Maia Lite 23M" and "Maia Lite 79M" — each with its own
applicationId (`com.mz.maia_lite_<size>`) and launcher label. Every
variant converts a released Maia-3 checkpoint with the same exporter and stays
under Maia-3's AGPL-3.0 license. The bundled asset is always
`assets/models/maia.onnx`; `tool/build_maia_variant.py` copies the selected
size's model there before building, and the committed default is the 3M file.

| Variant | Source model file | Bytes | SHA-256 |
| --- | --- | --- | --- |
| 3M | `assets/models/maia3-3m.onnx` | 13038260 | `7b97980186ec4f91034033551d5f21b0b474ec36da162f970627bb9766293e9d` |
| 5M | `assets/models/maia3-5m.onnx` | 21346652 | `ddae2aa893b5ca7ec94d24178871f1c337d09fd72ff38abe8d76b8ecf08cb942` |
| 23M | `assets/models/maia3-23m.onnx` | 92181609 | `c85615fbaf776c38756189b645a6608c15719cef5edcb365445b7e28caef03e8` |
| 79M | `assets/models/maia3-79m.onnx` | 316034244 | `3454b03ae78baa64a87b345fdb1a457265d912caec531039b074f07eda0d8010` |

Checkpoint provenance:

- 3M: <https://huggingface.co/UofTCSSLab/Maia3-ablate-3M>, revision
  `990dfd78e6403805dbbbb5fcfccd4b3d3e778cc1`, `maia3-3m.pt`, 12659441 bytes,
  SHA-256 `3a18b880cfc845658125d47ed4b3e5eff949d66420682d113886bce993817fa9`.
- 5M: <https://huggingface.co/UofTCSSLab/Maia3-5M>, revision
  `b6559de2398d7140b985f28fd2c19fb5e47ddabe`, `maia3-5m.pt`, 20968049 bytes,
  SHA-256 `ba14208b2992d85502f5fb501934abf6aaaeb355e9f3fdf90e326911f562524f`.
- 23M: <https://huggingface.co/UofTCSSLab/Maia3-23M>, revision
  `51a0145a8178046f7de23119160b136672deeb2b`, `maia3-23m.pt`, 91799307 bytes,
  SHA-256 `bce6cd1af5f0399ac7eed33fabb7a6a2ef6193662c2740f262bf93af7bfb3569`.
- 79M: see "Upstream source" above.

Each variant re-exports with the exporter used above:

```sh
python tool/export_maia3_onnx.py --model 5m --output assets/models/maia3-5m.onnx
python tool/export_maia3_onnx.py --model 23m --output assets/models/maia3-23m.onnx
```

The exporter verifies ONNX Runtime output against PyTorch for every size; the
5M and 23M exports matched with a maximum element error of about 1.3e-05.

## Stable 2.7 classifier and scanner

Stable 2.7 adds the pinned Open Brilly Finder Mute Exchange classifier ([source, hash and parity](docs/OPEN_BRILLY_FINDER_27.md)) and two Open Board Scanner ONNX models ([source, hashes and training disclosure](docs/BOARD_SCANNER_27.md#model-and-scope)). They do not replace the Maia 79M engine. The scanner was [accepted for Stable 2.7 on the disclosed basis](docs/decisions/2026-11-30-board-scanner-stable.md); this is not F-Droid adjudication or artifact qualification. Stable retains only its existing 79M Maia model; the Preview Dev 5M configuration is not promoted.

<a id="open-brilly-finder--preview-27-draft"></a>

## Open Brilly Finder — Preview 2.7

This is a separate move-classification model, not a replacement Maia engine.

- Project: [Open Brilly Finder](https://github.com/Dash1971/open-brilly-finder),
  revision `59cab58a8b63387d9775252f03a6875fe451f697`.
- Exact source: `studies/brilliant-exchange-2026-11-22/model/mute-exchange-model.json`.
- Bundled asset: `assets/classifiers/mute-exchange-model.json`, 480,186 bytes.
- SHA-256: `992a792a646b11e612486c4fe26796fc38ee47f395f2220b00d26db65ba1e27d`.
- 91 named features; 222 exported trees; cutoff `0.8193002847777424`.
  The upstream description's 400 trees is the training iteration cap, not the
  actual exported tree count. The asset is unchanged.
- License: AGPL-3.0-only, under the pinned project's LICENSE and source boundaries.

Runtime loading checks the asset's byte count and SHA-256. Dart inference is
checked against all 360 upstream parity fixtures. See the
[integration contract](docs/OPEN_BRILLY_FINDER_27.md) and
[third-party notices](THIRD_PARTY_NOTICES.md). No training stack, engine binary,
Node package or research corpus is added to the application bundle.
