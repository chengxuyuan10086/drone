<template>
  <div class="payment-confirmation">
    <el-page-header @back="goBack" content="支付确认"></el-page-header>
    
    <div class="payment-content">
      <el-card class="order-info-card">
        <template #header>
          <span class="card-title">订单信息</span>
        </template>
        
        <!-- 订单商品列表 -->
        <div class="order-items">
          <div v-for="item in orderItems" :key="item.id" class="order-item">
            <div class="item-image">
              <img :src="getProductImage(item.productImage) || defaultImage" :alt="item.productName" />
            </div>
            <div class="item-details">
              <h4>{{ item.productName }}</h4>
              <p class="item-spec">规格: {{ item.productSpec || '默认' }}</p>
              <p class="item-price">¥{{ item.price }} × {{ item.quantity }}</p>
            </div>
            <div class="item-total">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
          </div>
        </div>
        
        <!-- 收货信息 -->
        <div class="shipping-info">
          <div class="shipping-header">
            <h4>收货信息</h4>
            <el-button type="primary" size="small" @click="openAddressManageDialog">
              管理地址
            </el-button>
          </div>
          
          <!-- 地址选择下拉框 -->
          <el-select 
            v-model="selectedAddressId" 
            placeholder="请选择收货地址" 
            @change="onAddressChange"
            class="address-select"
          >
            <el-option
              v-for="addr in addressList" 
              :key="addr.id"
              :label="`${addr.consignee} ${addr.phone} ${fullAddress(addr)}`"
              :value="addr.id"
            >
              <div class="address-option">
                <span class="address-name">{{ addr.consignee }}</span>
                <span class="address-phone">{{ addr.phone }}</span>
                <span class="address-detail">{{ fullAddress(addr) }}</span>
                <el-tag v-if="addr.isDefault === 1" size="small" type="primary" class="default-tag">默认</el-tag>
              </div>
            </el-option>
          </el-select>
          
          <!-- 新增收货信息表单 -->
          <el-form 
            v-if="selectedAddressId === 'new'" 
            :model="shippingInfo" 
            label-width="80px" 
            class="shipping-form"
          >
            <el-form-item label="收货人">
              <el-input v-model="shippingInfo.consignee" placeholder="收货人姓名" />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="shippingInfo.phone" placeholder="联系电话" />
            </el-form-item>
            <el-form-item label="所在地区">
              <el-cascader
                v-model="selectedRegion"
                :options="regionOptions"
                :props="{ checkStrictly: false, emitPath: true }"
                placeholder="请选择省/市/区"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="详细地址">
              <el-input 
                v-model="shippingInfo.detailAddress" 
                type="textarea" 
                placeholder="详细收货地址" 
                :rows="3"
              />
            </el-form-item>
            <el-form-item label="设为默认">
              <el-switch v-model="shippingInfo.isDefault" />
            </el-form-item>
            <el-form-item label="订单备注">
              <el-input 
                v-model="shippingInfo.note" 
                type="textarea" 
                placeholder="订单备注（选填）" 
                :rows="2"
              />
            </el-form-item>
          </el-form>
          
          <!-- 显示选中的地址信息 -->
          <div v-else-if="selectedAddress" class="selected-address-display">
            <p><strong>收货人：</strong>{{ selectedAddress.consignee }}</p>
            <p><strong>联系电话：</strong>{{ selectedAddress.phone }}</p>
            <p><strong>收货地址：</strong>{{ fullAddress(selectedAddress) }}</p>
            <el-button type="text" @click="switchToNewAddress" class="edit-address-btn">编辑地址</el-button>
          </div>
        </div>
      </el-card>
      
      <!-- 支付方式选择 -->
      <el-card class="payment-method-card">
        <template #header>
          <span class="card-title">选择支付方式</span>
        </template>
        
        <div class="payment-methods">
          <el-radio-group v-model="selectedPaymentMethod">
            <div class="payment-method" v-for="method in paymentMethods" :key="method.value">
              <el-radio :label="method.value" border class="payment-radio">
                <div class="method-content">
                  <div class="method-icon">
                    <component :is="method.icon" class="icon" />
                  </div>
                  <div class="method-info">
                    <h4>{{ method.label }}</h4>
                    <p>{{ method.description }}</p>
                  </div>
                </div>
              </el-radio>
            </div>
          </el-radio-group>
        </div>
      </el-card>
      
      <!-- 订单金额汇总 -->
      <el-card class="order-summary-card">
        <div class="summary-row">
          <span>商品金额</span>
          <span>¥{{ orderAmount.toFixed(2) }}</span>
        </div>
        <div class="summary-row">
          <span>运费</span>
          <span>+ ¥{{ shippingFee.toFixed(2) }}</span>
        </div>
        <div class="summary-row discount" v-if="discountAmount > 0">
          <span>优惠金额</span>
          <span>- ¥{{ discountAmount.toFixed(2) }}</span>
        </div>
        <div class="summary-row total">
          <span>合计</span>
          <span class="total-amount">¥{{ totalAmount.toFixed(2) }}</span>
        </div>
        
        <el-button 
          type="danger" 
          size="large" 
          class="confirm-payment-btn"
          :disabled="!selectedPaymentMethod || !isShippingInfoValid"
          @click="confirmPayment"
        >
          确认支付 ¥{{ totalAmount.toFixed(2) }}
        </el-button>
      </el-card>
    </div>
    
    <!-- 地址管理对话框 -->
    <el-dialog
      v-model="addressManageDialogVisible"
      title="地址管理"
      width="80%"
      :close-on-click-modal="false"
      top="5vh"
      class="address-dialog"
    >
      <div class="address-manage-content">
        <div class="address-header">
          <h3>我的地址</h3>
          <el-button type="primary" @click="resetAddressForm" class="add-btn">
            <el-icon><Plus /></el-icon>
            新增地址
          </el-button>
        </div>
        
        <div class="address-list">
          <div 
            v-for="addr in addressList" 
            :key="addr.id" 
            class="address-item"
            :class="{ 'address-item-selected': selectedAddressId === addr.id }"
            @click="selectAddress(addr)"
          >
            <div class="address-content">
              <div class="address-main">
                <div class="address-info">
                  <div class="address-person">
                    <span class="name">{{ addr.consignee }}</span>
                    <span class="phone">{{ addr.phone }}</span>
                    <el-tag v-if="addr.isDefault === 1" type="warning" size="small" class="default-tag">默认</el-tag>
                  </div>
                  <div class="address-text">{{ fullAddress(addr) }}</div>
                </div>
                <div class="address-actions">
                  <el-button 
                    v-if="addr.isDefault !== 1" 
                    type="primary" 
                    plain 
                    size="small" 
                    @click.stop="setDefaultAddress(addr.id)"
                  >
                    设为默认
                  </el-button>
                  <el-button size="small" @click.stop="editAddress(addr)">
                    <el-icon><Edit /></el-icon>
                    编辑
                  </el-button>
                  <el-button size="small" type="danger" @click.stop="deleteAddress(addr.id)">
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <el-divider class="divider" />
        
        <div class="address-form-container">
          <h4>{{ currentAddressId ? '编辑地址' : '新增地址' }}</h4>
          <el-form 
            :model="currentAddressForm" 
            label-width="80px" 
            style="margin-top: 15px; max-width: 600px;"
            class="address-form"
          >
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="收货人">
                  <el-input v-model="currentAddressForm.consignee" placeholder="请输入收货人姓名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="联系电话">
                  <el-input v-model="currentAddressForm.phone" placeholder="请输入联系电话" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="所在地区">
              <el-cascader
                v-model="currentAddressForm.region"
                :options="regionOptions"
                :props="{ checkStrictly: false, emitPath: true }"
                placeholder="请选择省/市/区"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="详细地址">
              <el-input 
                v-model="currentAddressForm.address" 
                type="textarea" 
                placeholder="请输入详细收货地址" 
                :rows="3"
              />
            </el-form-item>
            <el-form-item label="设为默认">
              <el-switch v-model="currentAddressForm.isDefault" />
            </el-form-item>
            <el-form-item>
              <el-button @click="resetAddressForm">重置</el-button>
              <el-button type="primary" @click="saveAddress">
                <el-icon><Check /></el-icon>
                {{ currentAddressId ? '更新地址' : '保存地址' }}
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </el-dialog>
    
    <!-- 支付处理对话框 -->
    <el-dialog
      v-model="showPaymentDialog"
      title="支付处理中"
      width="30%"
      :show-close="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div class="payment-dialog-content">
        <el-progress 
          :percentage="paymentProgress" 
          :status="paymentProgress < 100 ? 'success' : 'success'" 
          :show-text="false"
        />
        <p class="payment-status-text">{{ paymentStatusText }}</p>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElDivider } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import { cartApi, orderApi, paymentApi, addressApi } from '@/api'
import { Star, Location, Wallet, CreditCard, Phone, Edit, Delete, Plus, Check } from '@element-plus/icons-vue'
import { getProductImage } from '@/utils/mediaUtils'

export default {
  name: 'PaymentConfirmation',
  setup() {
    const router = useRouter()
    const route = useRoute()
    
    // 订单相关数据
    const orderItems = ref([])
    const orderAmount = ref(0)
    const shippingFee = ref(0)
    const discountAmount = ref(0)
    const totalAmount = computed(() => orderAmount.value + shippingFee.value - discountAmount.value)
    
    // 收货信息
    const shippingInfo = reactive({
      consignee: '',
      phone: '',
      detailAddress: '', // 详细地址
      note: '',
      isDefault: false // 是否设为默认地址
    })
    
    // 地址相关
    const addressList = ref([])
    const selectedAddressId = ref('')
    const selectedAddress = computed(() => {
      if (selectedAddressId.value && selectedAddressId.value !== 'new') {
        return addressList.value.find(addr => addr.id === selectedAddressId.value)
      }
      return null
    })
    const selectedRegion = ref([]) // 当前选中的地区
    
    // 完整的地区数据
    const regionOptions = [
      {
        value: 'domestic',
        label: '国内',
        children: [
          {
            value: 'beijing',
            label: '北京市',
            children: [
              { value: 'chaoyang', label: '朝阳区' },
              { value: 'haidian', label: '海淀区' },
              { value: 'dongcheng', label: '东城区' },
              { value: 'xicheng', label: '西城区' },
              { value: 'fengtai', label: '丰台区' },
              { value: 'shijingshan', label: '石景山区' },
              { value: 'mentougou', label: '门头沟区' },
              { value: 'fangshan', label: '房山区' },
              { value: 'tongzhou', label: '通州区' },
              { value: 'shunyi', label: '顺义区' },
              { value: 'changping', label: '昌平区' },
              { value: 'daxing', label: '大兴区' },
              { value: 'huairou', label: '怀柔区' },
              { value: 'pinggu', label: '平谷区' },
              { value: 'miyun', label: '密云区' },
              { value: 'yanqing', label: '延庆区' }
            ]
          },
          {
            value: 'shanghai',
            label: '上海市',
            children: [
              { value: 'huangpu', label: '黄浦区' },
              { value: 'xuhui', label: '徐汇区' },
              { value: 'changning', label: '长宁区' },
              { value: 'jingan', label: '静安区' },
              { value: 'putuo', label: '普陀区' },
              { value: 'jiading', label: '嘉定区' },
              { value: 'pudong', label: '浦东新区' },
              { value: 'jinshan', label: '金山区' },
              { value: 'songjiang', label: '松江区' },
              { value: 'qingpu', label: '青浦区' },
              { value: 'fengxian', label: '奉贤区' },
              { value: 'chongming', label: '崇明区' }
            ]
          },
          {
            value: 'tianjin',
            label: '天津市',
            children: [
              { value: 'hekou', label: '和平区' },
              { value: 'hedong', label: '河东区' },
              { value: 'hexi', label: '河西区' },
              { value: 'nanjing', label: '南开区' },
              { value: 'hebei', label: '河北区' },
              { value: 'hongqiao', label: '红桥区' },
              { value: 'tanggu', label: '塘沽区' },
              { value: 'hangu', label: '汉沽区' },
              { value: 'dagang', label: '大港区' },
              { value: 'dongli', label: '东丽区' },
              { value: 'xiqing', label: '西青区' },
              { value: 'jinnan', label: '津南区' },
              { value: 'beichen', label: '北辰区' },
              { value: 'wuqing', label: '武清区' },
              { value: 'baodi', label: '宝坻区' },
              { value: 'binghaixin', label: '滨海新区' }
            ]
          },
          {
            value: 'chongqing',
            label: '重庆市',
            children: [
              { value: 'yuzhong', label: '渝中区' },
              { value: 'dadukou', label: '大渡口区' },
              { value: 'jiangbei', label: '江北区' },
              { value: 'shapingba', label: '沙坪坝区' },
              { value: 'jiulongpo', label: '九龙坡区' },
              { value: 'nanan', label: '南岸区' },
              { value: 'beibei', label: '北碚区' },
              { value: 'wansheng', label: '万盛区' },
              { value: 'shuangqiao', label: '双桥区' },
              { value: 'yubei', label: '渝北区' },
              { value: 'banan', label: '巴南区' },
              { value: 'qijiang', label: '綦江区' },
              { value: 'dafeng', label: '大足区' },
              { value: 'jiangjin', label: '江津区' },
              { value: 'hechuan', label: '合川区' },
              { value: 'yongchuan', label: '永川区' },
              { value: 'nanchuan', label: '南川区' }
            ]
          },
          {
            value: 'hebei',
            label: '河北省',
            children: [
              { value: 'shijiazhuang', label: '石家庄市' },
              { value: 'tangshan', label: '唐山市' },
              { value: 'qinhuangdao', label: '秦皇岛市' },
              { value: 'handan', label: '邯郸市' },
              { value: 'xingtai', label: '邢台市' },
              { value: 'baoding', label: '保定市' },
              { value: 'zhangjiakou', label: '张家口市' },
              { value: 'chengde', label: '承德市' },
              { value: 'cangzhou', label: '沧州市' },
              { value: 'langfang', label: '廊坊市' },
              { value: 'hengshui', label: '衡水市' }
            ]
          },
          {
            value: 'shanxi',
            label: '山西省',
            children: [
              { value: 'taiyuan', label: '太原市' },
              { value: 'datong', label: '大同市' },
              { value: 'yangquan', label: '阳泉市' },
              { value: 'zhangzhi', label: '长治市' },
              { value: 'jincheng', label: '晋城市' },
              { value: 'shuozhou', label: '朔州市' },
              { value: 'jinzhong', label: '晋中市' },
              { value: 'yuncheng', label: '运城市' },
              { value: 'xinzhou', label: '忻州市' },
              { value: 'linfen', label: '临汾市' },
              { value: 'lvliang', label: '吕梁市' }
            ]
          },
          {
            value: 'neimenggu',
            label: '内蒙古自治区',
            children: [
              { value: 'huhehaote', label: '呼和浩特市' },
              { value: 'baotou', label: '包头市' },
              { value: 'wuhai', label: '乌海市' },
              { value: 'chifeng', label: '赤峰市' },
              { value: 'tongliao', label: '通辽市' },
              { value: 'eerduosi', label: '鄂尔多斯市' },
              { value: 'hulunbeier', label: '呼伦贝尔市' },
              { value: 'bayannaoer', label: '巴彦淖尔市' },
              { value: 'wulanchabu', label: '乌兰察布市' },
              { value: 'xinganmeng', label: '兴安盟' },
              { value: 'xilinguolemeng', label: '锡林郭勒盟' },
              { value: 'alsmeng', label: '阿拉善盟' }
            ]
          },
          {
            value: 'liaoning',
            label: '辽宁省',
            children: [
              { value: 'shenyang', label: '沈阳市' },
              { value: 'dalian', label: '大连市' },
              { value: 'anshan', label: '鞍山市' },
              { value: 'wafangdian', label: '瓦房店市' },
              { value: 'fushun', label: '抚顺市' },
              { value: 'benxi', label: '本溪市' },
              { value: 'dandong', label: '丹东市' },
              { value: 'jinzhou', label: '锦州市' },
              { value: 'yingkou', label: '营口市' },
              { value: 'fuxin', label: '阜新市' },
              { value: 'liaoyang', label: '辽阳市' },
              { value: 'panjin', label: '盘锦市' },
              { value: 'tieling', label: '铁岭市' },
              { value: 'zhaoyang', label: '朝阳市' },
              { value: 'huludao', label: '葫芦岛市' }
            ]
          },
          {
            value: 'jilin',
            label: '吉林省',
            children: [
              { value: 'changchun', label: '长春市' },
              { value: 'jilin', label: '吉林市' },
              { value: 'siping', label: '四平市' },
              { value: 'liaoyuan', label: '辽源市' },
              { value: 'tonghua', label: '通化市' },
              { value: 'baishan', label: '白山市' },
              { value: 'songyuan', label: '松原市' },
              { value: 'baicheng', label: '白城市' },
              { value: 'yanbian', label: '延边朝鲜族自治州' }
            ]
          },
          {
            value: 'heilongjiang',
            label: '黑龙江省',
            children: [
              { value: 'haerbin', label: '哈尔滨市' },
              { value: 'qiqihar', label: '齐齐哈尔市' },
              { value: 'jixi', label: '鸡西市' },
              { value: 'huma', label: '鹤岗市' },
              { value: 'shuangyashan', label: '双鸭山市' },
              { value: 'daqing', label: '大庆市' },
              { value: 'yichun', label: '伊春市' },
              { value: 'jiamusi', label: '佳木斯市' },
              { value: 'qitaihe', label: '七台河市' },
              { value: 'mudanjiang', label: '牡丹江市' },
              { value: 'heihe', label: '黑河市' },
              { value: 'suihua', label: '绥化市' },
              { value: 'daxinganling', label: '大兴安岭地区' }
            ]
          },
          {
            value: 'jiangsu',
            label: '江苏省',
            children: [
              { value: 'nanjing', label: '南京市' },
              { value: 'wuxi', label: '无锡市' },
              { value: 'xuzhou', label: '徐州市' },
              { value: 'changzhou', label: '常州市' },
              { value: 'suzhou', label: '苏州市' },
              { value: 'nantong', label: '南通市' },
              { value: 'lianyungang', label: '连云港市' },
              { value: 'huaian', label: '淮安市' },
              { value: 'yancheng', label: '盐城市' },
              { value: 'yangzhou', label: '扬州市' },
              { value: 'zhenjiang', label: '镇江市' },
              { value: 'taizhou', label: '泰州市' },
              { value: 'suqian', label: '宿迁市' }
            ]
          },
          {
            value: 'zhejiang',
            label: '浙江省',
            children: [
              { value: 'hangzhou', label: '杭州市' },
              { value: 'ningbo', label: '宁波市' },
              { value: 'wenzhou', label: '温州市' },
              { value: 'jiaxing', label: '嘉兴市' },
              { value: 'huzhou', label: '湖州市' },
              { value: 'shaoxing', label: '绍兴市' },
              { value: 'jinhua', label: '金华市' },
              { value: 'quzhou', label: '衢州市' },
              { value: 'zhoushan', label: '舟山市' },
              { value: 'taizhou2', label: '台州市' },
              { value: 'lishui', label: '丽水市' }
            ]
          },
          {
            value: 'anhui',
            label: '安徽省',
            children: [
              { value: 'hefei', label: '合肥市' },
              { value: 'wuhu', label: '芜湖市' },
              { value: 'bengbu', label: '蚌埠市' },
              { value: 'huainan', label: '淮南市' },
              { value: 'maanshan', label: '马鞍山市' },
              { value: 'huaibei', label: '淮北市' },
              { value: 'tongling', label: '铜陵市' },
              { value: 'anqing', label: '安庆市' },
              { value: 'huangshan', label: '黄山市' },
              { value: 'chuzhou', label: '滁州市' },
              { value: 'fuyang', label: '阜阳市' },
              { value: 'suzhou', label: '宿州市' },
              { value: 'luan', label: '六安市' },
              { value: 'bozhou', label: '亳州市' },
              { value: 'chizhou', label: '池州市' },
              { value: 'xuancheng', label: '宣城市' }
            ]
          },
          {
            value: 'fujian',
            label: '福建省',
            children: [
              { value: 'fuzhou', label: '福州市' },
              { value: 'xiamen', label: '厦门市' },
              { value: 'putian', label: '莆田市' },
              { value: 'sanming', label: '三明市' },
              { value: 'quanzhou', label: '泉州市' },
              { value: 'zhangzhou', label: '漳州市' },
              { value: 'nanping', label: '南平市' },
              { value: 'longyan', label: '龙岩市' },
              { value: 'ningde', label: '宁德市' }
            ]
          },
          {
            value: 'jiangxi',
            label: '江西省',
            children: [
              { value: 'nanchang', label: '南昌市' },
              { value: 'jingdezhen', label: '景德镇市' },
              { value: 'pingxiang', label: '萍乡市' },
              { value: 'jiujiang', label: '九江市' },
              { value: 'xinyu', label: '新余市' },
              { value: 'yingtan', label: '鹰潭市' },
              { value: 'ganzhou', label: '赣州市' },
              { value: 'jian', label: '吉安市' },
              { value: 'yichun', label: '宜春市' },
              { value: 'fuzhou', label: '抚州市' },
              { value: 'shangrao', label: '上饶市' }
            ]
          },
          {
            value: 'shandong',
            label: '山东省',
            children: [
              { value: 'jinan', label: '济南市' },
              { value: 'qingdao', label: '青岛市' },
              { value: 'zibo', label: '淄博市' },
              { value: 'zaozhuang', label: '枣庄市' },
              { value: 'dongying', label: '东营市' },
              { value: 'yantai', label: '烟台市' },
              { value: 'weifang', label: '潍坊市' },
              { value: 'jining', label: '济宁市' },
              { value: 'taian', label: '泰安市' },
              { value: 'weihai', label: '威海市' },
              { value: 'rizhao', label: '日照市' },
              { value: 'laiwu', label: '莱芜市' },
              { value: 'linyi', label: '临沂市' },
              { value: 'dezhou', label: '德州市' },
              { value: 'liaocheng', label: '聊城市' },
              { value: 'binzhou', label: '滨州市' },
              { value: 'heze', label: '菏泽市' }
            ]
          },
          {
            value: 'henan',
            label: '河南省',
            children: [
              { value: 'zhengzhou', label: '郑州市' },
              { value: 'kaifeng', label: '开封市' },
              { value: 'luoyang', label: '洛阳市' },
              { value: 'pingdingshan', label: '平顶山市' },
              { value: 'anyang', label: '安阳市' },
              { value: 'hebi', label: '鹤壁市' },
              { value: 'xinxiang', label: '新乡市' },
              { value: 'jiaozuo', label: '焦作市' },
              { value: 'puyang', label: '濮阳市' },
              { value: 'xuchang', label: '许昌市' },
              { value: 'luohe', label: '漯河市' },
              { value: 'smx', label: '三门峡市' },
              { value: 'nanyang', label: '南阳市' },
              { value: 'shangqiu', label: '商丘市' },
              { value: 'xinyang', label: '信阳市' },
              { value: 'zhoukou', label: '周口市' },
              { value: 'zmd', label: '驻马店市' }
            ]
          },
          {
            value: 'hubei',
            label: '湖北省',
            children: [
              { value: 'wuhan', label: '武汉市' },
              { value: 'huangshi', label: '黄石市' },
              { value: 'shiyan', label: '十堰市' },
              { value: 'yichang', label: '宜昌市' },
              { value: 'xiangyang', label: '襄阳市' },
              { value: 'ezhou', label: '鄂州市' },
              { value: 'jingmen', label: '荆门市' },
              { value: 'xiaogan', label: '孝感市' },
              { value: 'jingzhou', label: '荆州市' },
              { value: 'huanggang', label: '黄冈市' },
              { value: 'xianning', label: '咸宁市' },
              { value: 'suizhou', label: '随州市' },
              { value: 'enshi', label: '恩施土家族苗族自治州' },
              { value: 'xiantao', label: '仙桃市' },
              { value: 'qianjiang', label: '潜江市' },
              { value: 'tianmen', label: '天门市' },
              { value: 'shennongjia', label: '神农架林区' }
            ]
          },
          {
            value: 'hunan',
            label: '湖南省',
            children: [
              { value: 'changsha', label: '长沙市' },
              { value: 'zhuzhou', label: '株洲市' },
              { value: 'xiangtan', label: '湘潭市' },
              { value: 'hengyang', label: '衡阳市' },
              { value: 'shaoyang', label: '邵阳市' },
              { value: 'yueyang', label: '岳阳市' },
              { value: 'changde', label: '常德市' },
              { value: 'zhangjiajie', label: '张家界市' },
              { value: 'yiyang', label: '益阳市' },
              { value: 'chenzhou', label: '郴州市' },
              { value: 'yongzhou', label: '永州市' },
              { value: 'huaihua', label: '怀化市' },
              { value: 'loudi', label: '娄底市' },
              { value: 'xiangxi', label: '湘西土家族苗族自治州' }
            ]
          },
          {
            value: 'guangdong',
            label: '广东省',
            children: [
              { value: 'guangzhou', label: '广州市' },
              { value: 'shaoguan', label: '韶关市' },
              { value: 'shenzhen', label: '深圳市' },
              { value: 'zhuhai', label: '珠海市' },
              { value: 'shantou', label: '汕头市' },
              { value: 'foshan', label: '佛山市' },
              { value: 'jiangmen', label: '江门市' },
              { value: 'zhanjiang', label: '湛江市' },
              { value: 'maoming', label: '茂名市' },
              { value: 'zhaoqing', label: '肇庆市' },
              { value: 'huizhou', label: '惠州市' },
              { value: 'meizhou', label: '梅州市' },
              { value: 'shanwei', label: '汕尾市' },
              { value: 'heyuan', label: '河源市' },
              { value: 'yangjiang', label: '阳江市' },
              { value: 'qingyuan', label: '清远市' },
              { value: 'dongguan', label: '东莞市' },
              { value: 'zhongshan', label: '中山市' },
              { value: 'chaozhou', label: '潮州市' },
              { value: 'jieyang', label: '揭阳市' },
              { value: 'yunfu', label: '云浮市' }
            ]
          },
          {
            value: 'guangxi',
            label: '广西壮族自治区',
            children: [
              { value: 'nanning', label: '南宁市' },
              { value: 'liuzhou', label: '柳州市' },
              { value: 'guilin', label: '桂林市' },
              { value: 'wuzhou', label: '梧州市' },
              { value: 'beihai', label: '北海市' },
              { value: 'fangchenggang', label: '防城港市' },
              { value: 'qinzhou', label: '钦州市' },
              { value: 'guigang', label: '贵港市' },
              { value: 'yulin', label: '玉林市' },
              { value: 'baise', label: '百色市' },
              { value: 'hezhou', label: '贺州市' },
              { value: 'hechi', label: '河池市' },
              { value: 'laibin', label: '来宾市' },
              { value: 'chongzuo', label: '崇左市' }
            ]
          },
          {
            value: 'hainan',
            label: '海南省',
            children: [
              { value: 'haikou', label: '海口市' },
              { value: 'sanya', label: '三亚市' },
              { value: 'sansha', label: '三沙市' },
              { value: 'wuzhishan', label: '五指山市' },
              { value: 'qionghai', label: '琼海市' },
              { value: 'wenchang', label: '文昌市' },
              { value: 'wanning', label: '万宁市' },
              { value: 'danzhou', label: '儋州市' },
              { value: 'lingshui', label: '陵水黎族自治县' },
              { value: 'baoting', label: '保亭黎族苗族自治县' },
              { value: 'qiongzhong', label: '琼中黎族苗族自治县' }
            ]
          },
          {
            value: 'sichuan',
            label: '四川省',
            children: [
              { value: 'chengdu', label: '成都市' },
              { value: 'zigong', label: '自贡市' },
              { value: 'panzhihua', label: '攀枝花市' },
              { value: 'luzhou', label: '泸州市' },
              { value: 'deyang', label: '德阳市' },
              { value: 'mianyang', label: '绵阳市' },
              { value: 'guangyuan', label: '广元市' },
              { value: 'suining', label: '遂宁市' },
              { value: 'neijiang', label: '内江市' },
              { value: 'leshan', label: '乐山市' },
              { value: 'nanchong', label: '南充市' },
              { value: 'meishan', label: '眉山市' },
              { value: 'yibin', label: '宜宾市' },
              { value: 'guangan', label: '广安市' },
              { value: 'dazhou', label: '达州市' },
              { value: 'yaan', label: '雅安市' },
              { value: 'bazhong', label: '巴中市' },
              { value: 'ziyang', label: '资阳市' },
              { value: 'aba', label: '阿坝藏族羌族自治州' },
              { value: 'ganzi', label: '甘孜藏族自治州' },
              { value: 'liangshan', label: '凉山彝族自治州' }
            ]
          },
          {
            value: 'guizhou',
            label: '贵州省',
            children: [
              { value: 'guiyang', label: '贵阳市' },
              { value: 'liupanshui', label: '六盘水市' },
              { value: 'zunyi', label: '遵义市' },
              { value: 'anshun', label: '安顺市' },
              { value: 'bijie', label: '毕节市' },
              { value: 'tongren', label: '铜仁市' },
              { value: 'qianxinan', label: '黔西南布依族苗族自治州' },
              { value: 'qiandongnan', label: '黔东南苗族侗族自治州' },
              { value: 'qiannan', label: '黔南布依族苗族自治州' }
            ]
          },
          {
            value: 'yunnan',
            label: '云南省',
            children: [
              { value: 'kunming', label: '昆明市' },
              { value: 'qujing', label: '曲靖市' },
              { value: 'yuxi', label: '玉溪市' },
              { value: 'baoshan', label: '保山市' },
              { value: 'zhaotong', label: '昭通市' },
              { value: 'lijiang', label: '丽江市' },
              { value: 'puer', label: '普洱市' },
              { value: 'lincang', label: '临沧市' },
              { value: 'chuxiong', label: '楚雄彝族自治州' },
              { value: 'honghe', label: '红河哈尼族彝族自治州' },
              { value: 'wenshan', label: '文山壮族苗族自治州' },
              { value: 'xishuangbanna', label: '西双版纳傣族自治州' },
              { value: 'dali', label: '大理白族自治州' },
              { value: 'dehong', label: '德宏傣族景颇族自治州' },
              { value: 'nujiang', label: '怒江傈僳族自治州' },
              { value: 'diqing', label: '迪庆藏族自治州' }
            ]
          },
          {
            value: 'xizang',
            label: '西藏自治区',
            children: [
              { value: 'lasa', label: '拉萨市' },
              { value: 'rikaze', label: '日喀则市' },
              { value: 'changdu', label: '昌都市' },
              { value: 'linzhi', label: '林芝市' },
              { value: 'shannan', label: '山南市' },
              { value: 'naqu', label: '那曲市' },
              { value: 'ali', label: '阿里地区' }
            ]
          },
          {
            value: 'shanxi2',
            label: '陕西省',
            children: [
              { value: 'xian', label: '西安市' },
              { value: 'tongchuan', label: '铜川市' },
              { value: 'baoji', label: '宝鸡市' },
              { value: 'xianyang', label: '咸阳市' },
              { value: 'weinan', label: '渭南市' },
              { value: 'yanan', label: '延安市' },
              { value: 'hanzhong', label: '汉中市' },
              { value: 'yulin', label: '榆林市' },
              { value: 'ankang', label: '安康市' },
              { value: 'shangluo', label: '商洛市' }
            ]
          },
          {
            value: 'gansu',
            label: '甘肃省',
            children: [
              { value: 'lanzhou', label: '兰州市' },
              { value: 'jiayuguan', label: '嘉峪关市' },
              { value: 'jinchang', label: '金昌市' },
              { value: 'baiyin', label: '白银市' },
              { value: 'tianshui', label: '天水市' },
              { value: 'wuwei', label: '武威市' },
              { value: 'zhangye', label: '张掖市' },
              { value: 'pingliang', label: '平凉市' },
              { value: 'jiuquan', label: '酒泉市' },
              { value: 'qingyang', label: '庆阳市' },
              { value: 'dingxi', label: '定西市' },
              { value: 'longnan', label: '陇南市' },
              { value: 'linxia', label: '临夏回族自治州' },
              { value: 'gannan', label: '甘南藏族自治州' }
            ]
          },
          {
            value: 'qinghai',
            label: '青海省',
            children: [
              { value: 'xining', label: '西宁市' },
              { value: 'haidong', label: '海东市' },
              { value: 'haibei', label: '海北藏族自治州' },
              { value: 'huangnan', label: '黄南藏族自治州' },
              { value: 'hainan', label: '海南藏族自治州' },
              { value: 'guoluo', label: '果洛藏族自治州' },
              { value: 'yushu', label: '玉树藏族自治州' },
              { value: 'haixi', label: '海西蒙古族藏族自治州' }
            ]
          },
          {
            value: 'ningxia',
            label: '宁夏回族自治区',
            children: [
              { value: 'yinchuan', label: '银川市' },
              { value: 'shizuishan', label: '石嘴山市' },
              { value: 'wuzhong', label: '吴忠市' },
              { value: 'guyuan', label: '固原市' },
              { value: 'zhongwei', label: '中卫市' }
            ]
          },
          {
            value: 'xinjiang',
            label: '新疆维吾尔自治区',
            children: [
              { value: 'wulumuqi', label: '乌鲁木齐市' },
              { value: 'kelamayi', label: '克拉玛依市' },
              { value: 'tulufan', label: '吐鲁番市' },
              { value: 'hami', label: '哈密市' },
              { value: 'changji', label: '昌吉回族自治州' },
              { value: 'boertala', label: '博尔塔拉蒙古自治州' },
              { value: 'bayinguoleng', label: '巴音郭楞蒙古自治州' },
              { value: 'akesu', label: '阿克苏地区' },
              { value: 'keshan', label: '克孜勒苏柯尔克孜自治州' },
              { value: 'geshun', label: '喀什地区' },
              { value: 'hetian', label: '和田地区' },
              { value: 'yili', label: '伊犁哈萨克自治州' },
              { value: 'tacheng', label: '塔城地区' },
              { value: 'aletai', label: '阿勒泰地区' },
              { value: 'shihezi', label: '石河子市' },
              { value: 'alaer', label: '阿拉尔市' },
              { value: 'tumushihe', label: '图木舒克市' },
              { value: 'wujiaqu', label: '五家渠市' },
              { value: 'beitun', label: '北屯市' },
              { value: 'tiemenguan', label: '铁门关市' },
              { value: 'shuanghe', label: '双河市' },
              { value: 'kalaqin', label: '可克达拉市' },
              { value: 'kunyu', label: '昆玉市' }
            ]
          }
        ]
      },
      {
        value: 'international',
        label: '国际',
        children: [
          { value: 'usa', label: '美国', children: [
            { value: 'california', label: '加利福尼亚州' },
            { value: 'newyork', label: '纽约州' },
            { value: 'florida', label: '佛罗里达州' },
            { value: 'texas', label: '德克萨斯州' },
            { value: 'illinois', label: '伊利诺伊州' }
          ]},
          { value: 'canada', label: '加拿大', children: [
            { value: 'ontario', label: '安大略省' },
            { value: 'quebec', label: '魁北克省' },
            { value: 'britishcolumbia', label: '不列颠哥伦比亚省' },
            { value: 'alberta', label: '阿尔伯塔省' }
          ]},
          { value: 'uk', label: '英国', children: [
            { value: 'england', label: '英格兰' },
            { value: 'scotland', label: '苏格兰' },
            { value: 'wales', label: '威尔士' },
            { value: 'northernireland', label: '北爱尔兰' }
          ]},
          { value: 'france', label: '法国', children: [
            { value: 'iledefrance', label: '法兰西岛大区' },
            { value: 'provence', label: '普罗旺斯-阿尔卑斯-蓝色海岸大区' },
            { value: 'aquitaine', label: '阿基坦大区' }
          ]},
          { value: 'germany', label: '德国', children: [
            { value: 'bavaria', label: '巴伐利亚州' },
            { value: 'nrw', label: '北莱茵-威斯特法伦州' },
            { value: 'badenwuerttemberg', label: '巴登-符腾堡州' }
          ]},
          { value: 'japan', label: '日本', children: [
            { value: 'tokyo', label: '东京都' },
            { value: 'osaka', label: '大阪府' },
            { value: 'kanagawa', label: '神奈川县' },
            { value: 'hiroshima', label: '广岛县' }
          ]},
          { value: 'southkorea', label: '韩国', children: [
            { value: 'seoul', label: '首尔特别市' },
            { value: 'busan', label: '釜山广域市' },
            { value: 'incheon', label: '仁川广域市' },
            { value: 'daejeon', label: '大田广域市' }
          ]},
          { value: 'australia', label: '澳大利亚', children: [
            { value: 'newsouthwales', label: '新南威尔士州' },
            { value: 'victoria', label: '维多利亚州' },
            { value: 'queensland', label: '昆士兰州' }
          ]}
        ]
      }
    ]
    
    // 地址管理对话框
    const addressManageDialogVisible = ref(false)
    const currentAddressId = ref(null)
    const currentAddressForm = reactive({
      consignee: '',
      phone: '',
      region: [],
      address: '',
      isDefault: false
    })
    
    // 支付方式选择
    const selectedPaymentMethod = ref(null)
    const paymentMethods = [
      { 
        value: 1, 
        label: '支付宝', 
        description: '使用支付宝安全支付', 
        icon: 'Wallet' 
      },
      { 
        value: 2, 
        label: '微信支付', 
        description: '使用微信安全支付', 
        icon: 'CreditCard' 
      },
      { 
        value: 3, 
        label: '银联支付', 
        description: '使用银联安全支付', 
        icon: 'CreditCard' 
      }
    ]
    
    // 支付处理状态
    const showPaymentDialog = ref(false)
    const paymentProgress = ref(0)
    const paymentStatusText = ref('正在处理支付...')
    
    // 默认图片
    const defaultImage = 'https://cube.elemecdn.com/3/73/75a3f288b166b23e3b8d90260e6.jpg'
    
    // 获取用户ID
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    
    // 验证收货信息是否完整
    const isShippingInfoValid = computed(() => {
      if (selectedAddressId.value === 'new') {
        // 新增地址模式
        return shippingInfo.consignee.trim() !== '' && 
               shippingInfo.phone.trim() !== '' && 
               selectedRegion.value.length > 0 &&
               shippingInfo.detailAddress.trim() !== ''
      } else if (selectedAddressId.value) {
        // 选择现有地址模式
        return true // 地址已经存在，无需验证
      }
      return false // 没有选择或新增地址
    })
    
    // 加载用户地址列表
    const loadAddressList = async () => {
      if (!user || !user.id) {
        ElMessage.error('请先登录')
        router.push('/login')
        return
      }
      
      try {
        const response = await addressApi.getAddressList(user.id)
        addressList.value = response.data || []
        
        // 如果有地址，默认选择第一个
        if (addressList.value.length > 0) {
          const defaultAddr = addressList.value.find(addr => addr.isDefault === 1)
          selectedAddressId.value = defaultAddr ? defaultAddr.id : addressList.value[0].id
        }
      } catch (error) {
        console.error('获取地址列表失败:', error)
        ElMessage.error('获取地址列表失败: ' + error.message)
      }
    }
    
    // 获取完整地址
    const fullAddress = (addr) => {
      if (!addr) return ''
      return `${addr.province || ''}${addr.city || ''}${addr.district || ''}${addr.address || ''}`
    }
    
    // 地址变化处理
    const onAddressChange = (val) => {
      if (val === 'new') {
        // 重置新地址表单
        shippingInfo.consignee = ''
        shippingInfo.phone = ''
        selectedRegion.value = []
        shippingInfo.detailAddress = ''
        shippingInfo.isDefault = false
      }
    }
    
    // 切换到新增地址模式
    const switchToNewAddress = () => {
      selectedAddressId.value = 'new'
    }
    
    // 获取购物车中选中的商品
    const loadSelectedCartItems = async () => {
      if (!user || !user.id) {
        ElMessage.error('请先登录')
        router.push('/login')
        return
      }
      
      try {
        // 从路由参数获取购物车ID列表
        const cartIds = route.query.cartIds ? route.query.cartIds.split(',').map(id => parseInt(id)) : []
        
        if (cartIds.length === 0) {
          ElMessage.error('没有选择要支付的商品')
          router.push('/cart')
          return
        }
        
        // 获取购物车列表
        const response = await cartApi.getCartList(user.id)
        const cartList = response.data
        
        // 筛选出选中的商品
        const selectedItems = cartList.filter(item => cartIds.includes(item.id))
        orderItems.value = selectedItems
        
        // 计算订单金额
        orderAmount.value = selectedItems.reduce((sum, item) => {
          return sum + (parseFloat(item.price || 0) * item.quantity)
        }, 0)
        
        // 设置默认运费和优惠金额
        shippingFee.value = 0 // 可根据业务规则计算
        discountAmount.value = 0 // 可根据优惠券等计算
        
        // 加载地址列表
        await loadAddressList()
      } catch (error) {
        console.error('获取购物车信息失败:', error)
        ElMessage.error('获取购物车信息失败: ' + error.message)
        router.push('/cart')
      }
    }
    
    // 确认支付
    const confirmPayment = async () => {
      if (!isShippingInfoValid.value) {
        ElMessage.error('请填写完整的收货信息')
        return
      }
      
      if (!selectedPaymentMethod.value) {
        ElMessage.error('请选择支付方式')
        return
      }
      
      try {
        // 显示支付处理对话框
        showPaymentDialog.value = true
        paymentProgress.value = 30
        paymentStatusText.value = '正在创建订单...'
        
        // 准备收货信息
        let addressInfo = {}
        if (selectedAddressId.value === 'new') {
          // 新增地址模式
          addressInfo = {
            shippingAddress: fullAddress({
              province: selectedRegion.value[1] || '',
              city: selectedRegion.value[2] || '',
              district: selectedRegion.value[3] || '',
              address: shippingInfo.detailAddress
            }),
            consignee: shippingInfo.consignee,
            phone: shippingInfo.phone,
            note: shippingInfo.note
          }
          
          // 如果设为默认，则保存到地址列表
          if (shippingInfo.isDefault) {
            const newAddress = {
              userId: user.id,
              consignee: shippingInfo.consignee,
              phone: shippingInfo.phone,
              province: selectedRegion.value[1],
              city: selectedRegion.value[2],
              district: selectedRegion.value[3],
              address: shippingInfo.detailAddress,
              isDefault: 1
            }
            await addressApi.addAddress(newAddress)
          }
        } else {
          // 选择现有地址模式
          const selected = addressList.value.find(addr => addr.id === selectedAddressId.value)
          if (selected) {
            addressInfo = {
              shippingAddress: fullAddress(selected),
              consignee: selected.consignee,
              phone: selected.phone,
              note: shippingInfo.note
            }
          }
        }
        
        // 创建订单
        const orderResponse = await orderApi.createOrder(
          user.id,
          orderItems.value.map(item => item.id),
          addressInfo.shippingAddress,
          addressInfo.consignee,
          addressInfo.phone,
          addressInfo.note
        )
        
        const order = orderResponse.data
        paymentProgress.value = 60
        paymentStatusText.value = '正在创建支付...'
        
        // 创建支付记录
        const paymentData = {
          orderId: order.id,
          orderNo: order.orderNo,
          userId: user.id,
          paymentAmount: totalAmount.value,
          paymentType: selectedPaymentMethod.value,
          paymentStatus: 0 // 未支付
        }
        
        const paymentResponse = await paymentApi.createPayment(paymentData)
        const payment = paymentResponse.data
        
        paymentProgress.value = 90
        paymentStatusText.value = '准备跳转支付...'
        
        // 准备支付参数
        paymentProgress.value = 100
        paymentStatusText.value = '准备跳转支付页面...'
        
        // 支付成功后跳转到支付处理页面
        setTimeout(() => {
          showPaymentDialog.value = false
          // 跳转到支付处理页面，传递支付ID、支付类型和订单ID
          // 同时传递订单号和金额用于沙箱支付
          router.push(`/payment/process?paymentId=${payment.id}&paymentType=${selectedPaymentMethod.value}&orderId=${order.id}&orderNo=${order.orderNo}&amount=${totalAmount.value}&useSandbox=true`)
        }, 1000)
        
      } catch (error) {
        console.error('支付处理失败:', error)
        showPaymentDialog.value = false
        
        if (error.code) {
          ElMessage.error(`支付失败 [${error.code}]: ${error.message}`)
        } else {
          ElMessage.error('支付处理失败: ' + error.message)
        }
      }
    }
    
    // 打开地址管理对话框
    const openAddressManageDialog = () => {
      addressManageDialogVisible.value = true
    }
    
    // 重置地址表单
    const resetAddressForm = () => {
      currentAddressForm.consignee = ''
      currentAddressForm.phone = ''
      currentAddressForm.region = []
      currentAddressForm.address = ''
      currentAddressForm.isDefault = false
      currentAddressId.value = null
    }
    
    // 编辑地址
    const editAddress = (address) => {
      currentAddressId.value = address.id
      currentAddressForm.consignee = address.consignee
      currentAddressForm.phone = address.phone
      currentAddressForm.region = [address.province, address.city, address.district]
      currentAddressForm.address = address.address
      currentAddressForm.isDefault = address.isDefault === 1
    }
    
    // 保存地址
    const saveAddress = async () => {
      if (!currentAddressForm.consignee || !currentAddressForm.phone || !currentAddressForm.address || currentAddressForm.region.length === 0) {
        ElMessage.error('请填写完整的地址信息')
        return
      }
      
      const addressData = {
        id: currentAddressId.value,
        userId: user.id,
        consignee: currentAddressForm.consignee,
        phone: currentAddressForm.phone,
        province: currentAddressForm.region[1], // 省份
        city: currentAddressForm.region[2],     // 城市
        district: currentAddressForm.region[3], // 区县
        address: currentAddressForm.address,
        isDefault: currentAddressForm.isDefault ? 1 : 0
      }
      
      try {
        let response
        if (currentAddressId.value) {
          // 更新地址
          response = await addressApi.updateAddress(addressData)
          ElMessage.success('地址更新成功')
        } else {
          // 新增地址
          response = await addressApi.addAddress(addressData)
          ElMessage.success('地址添加成功')
        }
        
        // 刷新地址列表
        await loadAddressList()
        resetAddressForm()
      } catch (error) {
        console.error('保存地址失败:', error)
        ElMessage.error('保存地址失败: ' + error.message)
      }
    }
    
    // 删除地址
    const deleteAddress = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除这个地址吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await addressApi.deleteAddress(id)
        ElMessage.success('地址删除成功')
        
        // 刷新地址列表
        await loadAddressList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除地址失败:', error)
          ElMessage.error('删除地址失败: ' + error.message)
        }
      }
    }
    
    // 设置默认地址
    const setDefaultAddress = async (id) => {
      try {
        await addressApi.setDefaultAddress(id)
        ElMessage.success('默认地址设置成功')
        
        // 刷新地址列表
        await loadAddressList()
      } catch (error) {
        console.error('设置默认地址失败:', error)
        ElMessage.error('设置默认地址失败: ' + error.message)
      }
    }
    
    // 选择地址
    const selectAddress = (addr) => {
      selectedAddressId.value = addr.id
      addressManageDialogVisible.value = false
    }
    
    // 返回上一页
    const goBack = () => {
      router.go(-1)
    }
    
    onMounted(() => {
      loadSelectedCartItems()
    })
    
    return {
      orderItems,
      orderAmount,
      shippingFee,
      discountAmount,
      totalAmount,
      shippingInfo,
      selectedAddressId,
      selectedAddress,
      addressList,
      selectedRegion,
      regionOptions,
      addressManageDialogVisible,
      currentAddressId,
      currentAddressForm,
      selectedPaymentMethod,
      paymentMethods,
      showPaymentDialog,
      paymentProgress,
      paymentStatusText,
      defaultImage,
      isShippingInfoValid,
      confirmPayment,
      goBack,
      getProductImage,
      fullAddress,
      onAddressChange,
      switchToNewAddress,
      openAddressManageDialog,
      resetAddressForm,
      editAddress,
      saveAddress,
      deleteAddress,
      setDefaultAddress,
      selectAddress
    }
  },
  components: {
    Star, Location, Wallet, CreditCard, Phone, Edit, Delete, Plus, Check, ElDivider
  }
}
</script>

<style scoped>
.payment-confirmation {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.payment-content {
  margin-top: 20px;
}

.order-info-card, .payment-method-card, .order-summary-card {
  margin-bottom: 20px;
}

.card-title {
  font-weight: bold;
  font-size: 16px;
}

.order-item {
  display: flex;
  align-items: center;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.order-item:last-child {
  border-bottom: none;
}

.item-image {
  width: 80px;
  height: 80px;
  margin-right: 15px;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 4px;
}

.item-details {
  flex: 1;
}

.item-details h4 {
  margin: 0 0 5px 0;
  font-size: 14px;
}

.item-spec {
  margin: 0 0 5px 0;
  font-size: 12px;
  color: #999;
}

.item-price {
  margin: 0;
  font-weight: bold;
  color: #e74c3c;
}

.item-total {
  font-weight: bold;
  color: #e74c3c;
  margin-left: 20px;
  min-width: 80px;
  text-align: right;
}

.shipping-info {
  margin-top: 20px;
}

.shipping-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.shipping-form {
  margin-top: 10px;
}

.selected-address-display {
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 6px;
  border: 1px dashed #dcdfe6;
}

.selected-address-display p {
  margin: 5px 0;
  font-size: 14px;
}

.edit-address-btn {
  margin-top: 10px;
  padding: 0;
}

.address-select {
  width: 100%;
  margin-bottom: 15px;
}

.address-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.address-name {
  font-weight: bold;
  margin-right: 10px;
}

.address-phone {
  margin-right: 10px;
  color: #606266;
}

.address-detail {
  flex: 1;
  color: #909399;
  margin-right: 10px;
}

.default-tag {
  margin-left: 5px;
}

.payment-methods {
  padding: 10px 0;
}

.payment-method {
  margin-bottom: 15px;
}

.payment-radio {
  width: 100%;
  border-radius: 8px;
  overflow: hidden;
}

.payment-radio :deep(.el-radio__input) {
  margin-top: 8px;
}

.method-content {
  display: flex;
  align-items: center;
  padding: 15px;
}

.method-icon {
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f0f9ff;
  border-radius: 8px;
  margin-right: 15px;
  border: 1px solid #b3d8ff;
}

.method-icon .icon {
  font-size: 24px;
  color: #409eff;
}

.method-info h4 {
  margin: 0 0 5px 0;
  font-size: 16px;
  color: #303133;
}

.method-info p {
  margin: 0;
  font-size: 13px;
  color: #909399;
}

.order-summary-card {
  position: sticky;
  bottom: 20px;
  z-index: 100;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.summary-row:last-child {
  border-bottom: none;
}

.summary-row.discount {
  color: #e74c3c;
}

.summary-row.total {
  font-weight: bold;
  font-size: 16px;
  padding-top: 15px;
  border-top: 2px solid #f0f0f0;
}

.total-amount {
  color: #e74c3c;
  font-size: 20px;
}

.confirm-payment-btn {
  width: 100%;
  margin-top: 20px;
  height: 50px;
  font-size: 16px;
}

.payment-dialog-content {
  text-align: center;
  padding: 20px 0;
}

.payment-status-text {
  margin-top: 15px;
  font-size: 14px;
  color: #666;
}

/* 地址管理对话框样式 */
.address-dialog :deep(.el-dialog) {
  max-height: 80vh;
  overflow-y: auto;
}

.address-manage-content {
  padding: 10px 0;
}

.address-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.address-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.add-btn {
  display: flex;
  align-items: center;
  gap: 5px;
}

.address-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 15px;
  margin-bottom: 20px;
}

.address-item {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}

.address-item:hover {
  border-color: #c6e2ff;
  box-shadow: 0 4px 8px rgba(144, 147, 153, 0.15);
  transform: translateY(-2px);
}

.address-item-selected {
  border-color: #409eff;
  background-color: #ecf5ff;
  box-shadow: 0 4px 8px rgba(64, 158, 255, 0.2);
}

.address-content {
  width: 100%;
}

.address-main {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.address-info {
  flex: 1;
}

.address-person {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  gap: 10px;
}

.address-person .name {
  font-weight: bold;
  font-size: 15px;
  color: #303133;
}

.address-person .phone {
  color: #606266;
  font-size: 14px;
}

.default-tag {
  margin-left: 8px;
}

.address-text {
  font-size: 13px;
  color: #909399;
  line-height: 1.4;
}

.address-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  align-items: flex-end;
  min-width: 80px;
}

.address-actions .el-button {
  padding: 6px 10px;
  font-size: 12px;
  min-height: auto;
}

.divider {
  margin: 20px 0;
}

.address-form-container h4 {
  margin: 0 0 15px;
  font-size: 16px;
  color: #303133;
}

.address-form {
  padding: 0 10px;
}

@media (max-width: 768px) {
  .address-list {
    grid-template-columns: 1fr;
  }
  
  .address-main {
    flex-direction: column;
    gap: 10px;
  }
  
  .address-actions {
    align-items: flex-start;
  }
}
</style>