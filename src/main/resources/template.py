import sys
import json

def run():
    result = {
        "status": "success",
        "message": "Hello from Python container!"
    }
    print(json.dumps(result))
    sys.stdout.flush()
    # USER_CODE_PLACEHOLDER

def main():
    try:
        result = run()
        print(json.dumps({"status": "success", "result": result}))
    except Exception as e:
        print(json.dumps({"status": "error", "message": str(e)}))
    finally:
        sys.stdout.flush()

if __name__ == "__main__":
    main()