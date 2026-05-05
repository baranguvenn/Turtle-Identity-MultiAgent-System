from flask import Flask, request, jsonify
import torch
import torch.nn as nn
from torchvision import models, transforms
from PIL import Image
import io

app = Flask(__name__)


num_classes = sum(1 for line in open('classes.txt'))
model = models.resnet18()
num_ftrs = model.fc.in_features
model.fc = nn.Linear(num_ftrs, num_classes)


model.load_state_dict(torch.load('turtle_model.pt', map_location=torch.device('cpu')))
model.eval()


with open('classes.txt', 'r') as f:
    class_names = [line.strip() for line in f.readlines()]


preprocess = transforms.Compose([
    transforms.Resize(256),          
    transforms.CenterCrop(224),      
    transforms.ToTensor(),
    transforms.Normalize([0.485, 0.456, 0.406], [0.229, 0.224, 0.225])
])

@app.route('/predict', methods=['POST'])
def predict():
    if 'image' not in request.files:
        return jsonify({"error": "Resim gönderilmedi"}), 400
    
    file = request.files['image']
    img_bytes = file.read()
    image = Image.open(io.BytesIO(img_bytes)).convert('RGB')
    
    input_tensor = preprocess(image).unsqueeze(0)
    
    with torch.no_grad():
        outputs = model(input_tensor)
        _, preds = torch.max(outputs, 1)
        
        
    confidence = torch.nn.functional.softmax(outputs / 0.1, dim=1)[0][preds[0]].item()
    return jsonify({
        "turtle_id": class_names[preds[0]],
        "confidence": round(confidence, 2)
    })

if __name__ == '__main__':
    print("Yapay Zeka API'si hazır! Java'dan resim bekliyor...")
    app.run(host='0.0.0.0', port=5000)