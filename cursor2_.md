# 项目运行指南
_Exported on 2026/3/27 at GMT+8 0:54:50 from Cursor (2.6.13)_

---

**User**

我要如何运行这个项目

---

**Cursor**

<think>
The user is asking how to run this project. Let me first explore the project structure to understand what kind of project this is.

<think>
Let me read the README and requirements to understand the project better.

<think>
Now I have a good understanding of the project. Let me also check the src directory for key files.
</think>

根据项目内容，这是一个**DotNeuralNet**——用于盲文（Braille）识别的轻量级神经网络项目，基于 YOLO 模型。

以下是运行该项目的方法：

---

## 1. 环境准备

### 安装系统依赖
```bash
apt-get update && apt-get install ffmpeg libsm6 libxext6 -y
```

### 安装 Python 依赖
```bash
pip install -r requirements.txt
```

### 克隆 YOLOv5（推荐）
README 中提到需要克隆 YOLOv5 仓库：
```bash
git clone https://github.com/ultralytics/yolov5
cd yolov5
pip install -r requirements.txt
```

---

## 2. 推理（推荐起步方式）

直接运行 `src/inference.py` 或 `src/demo.py`：

```bash
python src/inference.py
```

核心推理流程示例：

```python
from ultralytics import YOLO
from convert import convert_to_braille_unicode, parse_xywh_and_class

MODEL_PATH = "./weights/yolov8_braille.pt"
IMAGE_PATH = "./assets/alpha-numeric.jpeg"
CONF = 0.15

model = YOLO(MODEL_PATH)
res = model.predict(IMAGE_PATH, save=True, save_txt=True, exist_ok=True, conf=CONF)
boxes = res[0].boxes
list_boxes = parse_xywh_and_class(boxes)

for box_line in list_boxes:
    line_str = ""
    for cls in box_line[:, -1]:
        line_str += convert_to_braille_unicode(model.names[int(cls)])
    print(line_str)
```

---

## 3. 在线体验

不想本地运行的话，可以直接访问在线演示：

> https://huggingface.co/spaces/snoop2head/braille-detection

---

## 4. 项目结构概览

| 目录/文件 | 用途 |
|---|---|
| `weights/` | 预训练权重（YOLOv5/YOLOv8） |
| `assets/` | 测试图片 |
| `src/inference.py` | 推理入口 |
| `src/demo.py` | 演示脚本 |
| `src/train.py` | 训练脚本 |
| `src/model.py` | 模型定义 |
| `src/convert.py` | 结果转盲文 Unicode |

推荐从 `src/inference.py` 开始运行即可。

---

**User**

我本地用了虚拟环境，还要再虚拟环境下运行apt-get update && apt-get install ffmpeg libsm6 libxext6 -y嘛

---

**Cursor**

<think>
The user is asking whether they need to run `apt-get update && apt-get install ffmpeg libsm6 libxext6 -y` within their virtual environment. This is a simple question about system package management vs Python virtual environments.

The answer is: No, `apt-get` is a system-level package manager and is NOT affected by Python virtual environments. You should run it directly in the system shell, not within the Python virtual environment.

Let me just answer this question directly.
</think>

不需要。`apt-get` 是 Linux 系统级包管理器，和 Python 虚拟环境完全无关。你可以在系统终端（虚拟环境内外都行）中直接运行：

```bash
apt-get update && apt-get install ffmpeg libsm6 libxext6 -y
```

Python 虚拟环境只隔离 Python 包（`pip install` 安装的东西），不会影响系统级别的依赖安装。

安装完系统依赖后，再在虚拟环境中安装 Python 依赖：

```bash
pip install -r requirements.txt
```

